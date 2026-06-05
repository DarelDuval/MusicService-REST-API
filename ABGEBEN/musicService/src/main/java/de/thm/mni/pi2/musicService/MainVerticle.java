package de.thm.mni.pi2.musicService;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.jdbcclient.JDBCConnectOptions;
import io.vertx.jdbcclient.JDBCPool;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.PoolOptions;

public class MainVerticle extends AbstractVerticle {

  private Pool pool;

  //  LA MÉTHODE MAIN POUR EXÉCUTER FACILEMENT
  public static void main(String[] args) {
    Vertx vertx = Vertx.vertx();
    vertx.deployVerticle(new MainVerticle());
  }

  @Override
  public void start(Promise<Void> startPromise) {
    // Configuration DB
    JDBCConnectOptions connectOptions = new JDBCConnectOptions()
      .setJdbcUrl("jdbc:mariadb://localhost:3306/musicService?useSSL=false")
      .setUser("root")
      .setPassword("Ubuntu123!");

    pool = JDBCPool.pool(vertx, connectOptions, new PoolOptions().setMaxSize(10));

    // Test de connexion avant de lancer le serveur
    pool.query("SELECT 1").execute()
      .onSuccess(v -> {
        System.out.println(" Database Connected");
        setupServer(startPromise);
      })
      .onFailure(err -> {
        System.err.println(" DB Connection Failed: " + err.getMessage());
        startPromise.fail(err);
      });
  }

  private void setupServer(Promise<Void> startPromise) {
    Router router = Router.router(vertx);
    router.route().handler(BodyHandler.create());

    MusicApi api = new MusicApi(pool);

    // Routes pour Users
    router.get("/users").handler(api::getAllUsers);
    router.get("/users/:id").handler(api::getUserById);
    router.post("/users").handler(api::createUser);
    router.delete("/users/:userId").handler(api::deleteUser);

    // Routes pour Songs
    router.post("/songs").handler(api::createSong);
    router.delete("/songs/:songId").handler(api::deleteSong);

    // Routes pour Associations
    router.post("/users/:userId/songs/:songId").handler(api::addSongToUser);
    router.get("/users/:userId/songs").handler(api::getUserSongs);
    router.delete("/users/:userId/songs/:songId").handler(api::removeSongFromUser);

    // Santé
    router.get("/health").handler(ctx -> ctx.response().end("{\"status\":\"ok\"}"));

    vertx.createHttpServer().requestHandler(router).listen(8888)
      .onSuccess(s -> System.out.println("Server online at http://localhost:8888"))
      .onFailure(startPromise::fail);
  }
}
