package com.dormming.repository.jdbc;

import com.dormming.model.User;
import com.dormming.model.UserId;
import com.dormming.repository.UserRepository;
import java.sql.Types;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

/** Users in Postgres: id, email and password hash as columns, the profile as one JSON document. */
@Repository
@Profile("postgres")
public class JdbcUserRepository implements UserRepository {

    /** What the data column holds for one user. */
    record Doc(String id, String email, String displayName, String photo) {
    }

    private final JdbcClient db;
    private final ObjectMapper json;

    public JdbcUserRepository(JdbcClient db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    @Override
    public User save(User user) {
        String data = json.writeValueAsString(new Doc(user.id().value(), user.email(), user.displayName(), user.photo()));
        db.sql("""
                insert into users (id, email, data) values (:id, :email, cast(:data as jsonb))
                on conflict (id) do update set email = excluded.email, data = excluded.data
                """)
                .param("id", user.id().value())
                .param("email", user.email())
                .param("data", data)
                .update();
        return user;
    }

    @Override
    public Optional<User> findById(UserId id) {
        return one("select data::text from users where id = :id", "id", id.value());
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return one("select data::text from users where lower(email) = lower(:email)", "email", email.strip());
    }

    @Override
    public void delete(UserId id) {
        db.sql("delete from users where id = :id").param("id", id.value()).update();
    }

    @Override
    public void savePasswordHash(UserId id, String hash) {
        db.sql("update users set password_hash = :hash where id = :id")
                .param("hash", hash, Types.VARCHAR)
                .param("id", id.value())
                .update();
    }

    @Override
    public Optional<String> passwordHashOf(UserId id) {
        List<String> rows = db.sql("select password_hash from users where id = :id")
                .param("id", id.value())
                .query((rs, n) -> rs.getString(1))
                .list();
        return rows.isEmpty() ? Optional.empty() : Optional.ofNullable(rows.get(0));
    }

    private Optional<User> one(String sql, String name, String value) {
        List<String> rows = db.sql(sql).param(name, value).query((rs, n) -> rs.getString(1)).list();
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        Doc d = json.readValue(rows.get(0), Doc.class);
        return Optional.of(new User(new UserId(d.id()), d.email(), d.displayName(), d.photo()));
    }
}
