package de.thm.mni.pi2.musicService;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.Tuple;

public class MusicApi {
  private final Pool pool;

  public MusicApi(Pool pool) {
    this.pool = pool;
  }

  // --- USERS ---

  public void getAllUsers(RoutingContext ctx) {
    pool.query("SELECT UserID, UserName, Email FROM users").execute()
      .onSuccess(rows -> {
        JsonArray users = new JsonArray();
        rows.forEach(row -> users.add(new JsonObject()
          .put("id", row.getInteger("UserID"))
          .put("username", row.getString("UserName"))
          .put("email", row.getString("Email"))));
        ctx.response().putHeader("Content-Type", "application/json").end(users.encode());
      })
      .onFailure(err -> ctx.response().setStatusCode(500).end());
  }

  public void getUserById(RoutingContext ctx) {
    String idParam = ctx.pathParam("id");
    int userId;
    try {
      userId = Integer.parseInt(idParam);
    } catch (NumberFormatException e) {
      ctx.response().setStatusCode(400).end("Invalid user id");
      return;
    }

    pool.preparedQuery("SELECT UserID, UserName, Email FROM users WHERE UserID = ?")
      .execute(Tuple.of(userId))
      .onSuccess(rows -> {
        if (rows.size() == 0) {
          ctx.response().setStatusCode(404).end();
          return;
        }
        var row = rows.iterator().next();
        ctx.response().putHeader("Content-Type", "application/json").end(new JsonObject()
          .put("id", row.getInteger("UserID"))
          .put("username", row.getString("UserName"))
          .put("email", row.getString("Email")).encode());
      })
      .onFailure(err -> ctx.response().setStatusCode(500).end());
  }

  public void createUser(RoutingContext ctx) {
    JsonObject body = ctx.body().asJsonObject();
    if (body == null || body.getString("username") == null || body.getString("email") == null) {
      ctx.response().setStatusCode(400).end("Missing fields");
      return;
    }

    String u = body.getString("username").trim();
    String e = body.getString("email").trim();

    pool.preparedQuery("INSERT INTO users (UserName, Email) VALUES (?, ?)")
      .execute(Tuple.of(u, e))
      .compose(res -> pool.query("SELECT LAST_INSERT_ID() AS id").execute())
      .onSuccess(rows -> {
        int id = rows.iterator().next().getInteger("id");
        ctx.response().setStatusCode(201).end(new JsonObject().put("id", id).put("username", u).put("email", e).encode());
      })
      .onFailure(err -> ctx.response().setStatusCode(409).end("Email already exists"));
  }

  public void deleteUser(RoutingContext ctx) {
    int userId = Integer.parseInt(ctx.pathParam("userId"));
    pool.preparedQuery("DELETE FROM users WHERE UserID = ?").execute(Tuple.of(userId))
      .onSuccess(res -> ctx.response().setStatusCode(res.rowCount() == 0 ? 404 : 204).end())
      .onFailure(err -> ctx.response().setStatusCode(500).end());
  }

  // --- SONGS ---

  public void createSong(RoutingContext ctx) {
    JsonObject body = ctx.body().asJsonObject();
    if (body == null || body.getString("songName") == null) {
      ctx.response().setStatusCode(400).end("songName is required");
      return;
    }

    String s = body.getString("songName").trim();
    String g = body.getString("genre");

    pool.preparedQuery("INSERT INTO songs (SongName, Genre) VALUES (?, ?)")
      .execute(Tuple.of(s, g))
      .compose(res -> pool.query("SELECT LAST_INSERT_ID() AS id").execute())
      .onSuccess(rows -> {
        int id = rows.iterator().next().getInteger("id");
        ctx.response().setStatusCode(201).end(new JsonObject().put("id", id).put("songName", s).put("genre", g).encode());
      })
      .onFailure(err -> ctx.response().setStatusCode(500).end());
  }

  public void deleteSong(RoutingContext ctx) {
    int songId = Integer.parseInt(ctx.pathParam("songId"));
    pool.preparedQuery("DELETE FROM songs WHERE SongID = ?").execute(Tuple.of(songId))
      .onSuccess(res -> ctx.response().setStatusCode(res.rowCount() == 0 ? 404 : 204).end())
      .onFailure(err -> ctx.response().setStatusCode(500).end());
  }

  // --- ASSOCIATIONS (Users <-> Songs) ---

  public void addSongToUser(RoutingContext ctx) {
    int userId = Integer.parseInt(ctx.pathParam("userId"));
    int songId = Integer.parseInt(ctx.pathParam("songId"));

    pool.preparedQuery("INSERT INTO users_songs (UserID, SongID) VALUES (?, ?)")
      .execute(Tuple.of(userId, songId))
      .onSuccess(res -> ctx.response().setStatusCode(201).end())
      .onFailure(err -> ctx.response().setStatusCode(409).end("Already assigned or Invalid ID"));
  }

  public void getUserSongs(RoutingContext ctx) {
    int userId = Integer.parseInt(ctx.pathParam("userId"));

    pool.preparedQuery("SELECT s.SongID, s.SongName, s.Genre FROM songs s " +
        "JOIN users_songs us ON us.SongID = s.SongID WHERE us.UserID = ?")
      .execute(Tuple.of(userId))
      .onSuccess(rows -> {
        JsonArray songs = new JsonArray();
        rows.forEach(row -> songs.add(new JsonObject()
          .put("id", row.getInteger("SongID"))
          .put("songName", row.getString("SongName"))
          .put("genre", row.getString("Genre"))));
        ctx.response().putHeader("Content-Type", "application/json").end(songs.encode());
      })
      .onFailure(err -> ctx.response().setStatusCode(500).end());
  }

  public void removeSongFromUser(RoutingContext ctx) {
    int userId = Integer.parseInt(ctx.pathParam("userId"));
    int songId = Integer.parseInt(ctx.pathParam("songId"));

    pool.preparedQuery("DELETE FROM users_songs WHERE UserID = ? AND SongID = ?")
      .execute(Tuple.of(userId, songId))
      .onSuccess(res -> ctx.response().setStatusCode(res.rowCount() == 0 ? 404 : 204).end())
      .onFailure(err -> ctx.response().setStatusCode(500).end());
  }
}
