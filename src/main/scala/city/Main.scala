package city

import cats.effect._
import city.http.Routes
import city.repo.{InventoryRepository, OrderRepository}
import city.services.{OrderService, SchedulerService}
import city.time.Clock
import org.http4s.ember.server._
import org.http4s.server.middleware.Logger
import com.comcast.ip4s._


object Main extends IOApp.Simple {

  def run: IO[Unit] = for {
    // Infra (in-memory “DB”)
    clock      <- Clock.make[IO]()                                              // “tiempo” del sistema
    invRepo    <- InventoryRepository.make[IO]()                                 // stock materiales
    orderRepo  <- OrderRepository.make[IO]()                                     // órdenes

    // Semillas de materiales (elige los que quieras según el enunciado)
    _          <- invRepo.reload(Map(
      domain.Material.Ce -> 1000,
      domain.Material.Gr -> 600,
      domain.Material.Ar -> 900,
      domain.Material.Ma -> 200,
      domain.Material.Ad -> 1000
    ))

    // Dom & App services
    scheduler  =  new SchedulerService[IO](orderRepo)
    orderSrv   =  new OrderService[IO](orderRepo, invRepo, scheduler, clock)

    // HTTP
    httpApp    =  Routes.httpApp(orderSrv, invRepo, clock)
    finalApp   =  Logger.httpApp(logHeaders = true, logBody = true)(httpApp)

    _ <- EmberServerBuilder
      .default[IO]
      .withHost(host"0.0.0.0")
      .withPort(port"8080")
      .withHttpApp(finalApp)
      .build
      .useForever
  } yield ()
}
