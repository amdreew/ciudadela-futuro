package city.http

import cats.effect.Concurrent            // <-- nuevo
import cats.syntax.all._
import city.domain._
import city.http.dto._
import city.http.dto.DTOs._
import city.repo.InventoryRepository
import city.services.OrderService
import city.time.Clock
import io.circe.syntax._
import org.http4s._
import org.http4s.dsl.Http4sDsl
import org.http4s.circe._                // trae asJsonDecode / JsonDecoder
import java.time.LocalDate
import city.http.dto.JsonCodecs.given


object Routes {

  def httpApp[F[_]: Concurrent](        // <-- antes: Sync; ahora Concurrent
                                        orderSrv: OrderService[F],
                                        invRepo: InventoryRepository[F],
                                        clock: Clock[F]
                               ): HttpApp[F] = {
    val dsl = new Http4sDsl[F] {}; import dsl._

    val routes = HttpRoutes.of[F] {

      // Health
      case GET -> Root / "health" => Ok("""{"status":"ok"}""")

      // Crear orden (solicitud + programación)
      case req @ POST -> Root / "api" / "orders" =>
        for {
          body <- req.asJsonDecode[CreateOrderReq]
          kind <- parseKind(body.kind).leftMap(new RuntimeException(_)).liftTo[F]
          date <- parseDate(body.requestedAt).leftMap(new RuntimeException(_)).liftTo[F]
          ord  <- orderSrv.requestOrder(kind, Coordinates(body.x, body.y), date)
          res   = CreateOrderRes(
            id = ord.id.value,
            start = ord.plannedStart.toString,
            end = ord.plannedEnd.toString,
            status = ord.status.toString
          )
          rsp  <- Created(res.asJson)
        } yield rsp

      // Listar órdenes
      case GET -> Root / "api" / "orders" =>
        orderSrv.listOrders.flatMap(os => Ok(os.asJson))

      // Recargar materiales
      case req @ POST -> Root / "api" / "materials" / "reload" =>
        for {
          body   <- req.asJsonDecode[ReloadReq]
          deltas <- parseMaterials(body.materials).leftMap(new RuntimeException(_)).liftTo[F]
          _      <- invRepo.reload(deltas)
          inv    <- invRepo.get
          rsp    <- Ok(inv.stock.map { case (m, q) => m.code -> q }.asJson)
        } yield rsp

      // Fecha fin de proyecto
      case GET -> Root / "api" / "project" / "finish" =>
        orderSrv.projectFinishDate.flatMap {
          case Some(d) => Ok(Map("finishDate" -> d.toString).asJson)
          case None    => Ok(Map("finishDate" -> "N/A").asJson)
        }

      // Reporte simple
      case GET -> Root / "api" / "reports" / "summary" =>
        orderSrv.summary.flatMap { case (pending, inProg, finishedByType) =>
          Ok(SummaryRes(pending, inProg, finishedByType).asJson)
        }

      // Clock controls (útil para “mañana” y “noche”)
      case req @ POST -> Root / "api" / "clock" / "set" =>
        req.params.get("date") match {
          case Some(s) =>
            parseDate(s).leftMap(new RuntimeException(_)).liftTo[F].flatMap(clock.setDate) *> Ok()
          case None    => BadRequest("Query param ?date=YYYY-MM-DD requerido")
        }

      case GET -> Root / "api" / "clock" / "now" =>
        clock.getDate.flatMap(d => Ok(Map("date" -> d.toString).asJson))

      // “Mañana”: pasar a En Progreso
      case req @ POST -> Root / "api" / "checks" / "morning" =>
        val dateE = req.params.get("date").map(parseDate)
        val eff   = dateE match {
          case Some(Right(d)) => orderSrv.morningCheck(d)
          case Some(Left(err))=> Concurrent[F].raiseError[Int](new RuntimeException(err))
          case None           => clock.getDate.flatMap(orderSrv.morningCheck)
        }
        eff.flatMap(n => Ok(Map("startedToday" -> n).asJson))

      // “Noche”: pasar a Finalizado
      case req @ POST -> Root / "api" / "checks" / "night" =>
        val dateE = req.params.get("date").map(parseDate)
        val eff   = dateE match {
          case Some(Right(d)) => orderSrv.nightCheck(d)
          case Some(Left(err))=> Concurrent[F].raiseError[Int](new RuntimeException(err))
          case None           => clock.getDate.flatMap(orderSrv.nightCheck)
        }
        eff.flatMap(n => Ok(Map("finishedToday" -> n).asJson))
    }

    routes.orNotFound
  }
}