package com.dormming.repository.jdbc;

import com.dormming.model.Dorm;
import com.dormming.model.DormCreator;
import com.dormming.model.DormMember;
import com.dormming.model.InviteCode;
import com.dormming.model.UserId;
import com.dormming.repository.DormRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

/** Dorms in Postgres: id and invite code as columns, the name and members as one JSON document. */
@Repository
@Profile("postgres")
public class JdbcDormRepository implements DormRepository {

    record MemberDoc(String userId, String role, Instant joinedAt) {
    }

    record Doc(String id, String name, String code, List<MemberDoc> members) {
    }

    private final JdbcClient db;
    private final ObjectMapper json;

    public JdbcDormRepository(JdbcClient db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    @Override
    public Dorm save(Dorm dorm) {
        List<MemberDoc> members = dorm.members().stream()
                .map(m -> new MemberDoc(m.userId().value(), m.role(), m.joinedAt())).toList();
        String data = json.writeValueAsString(new Doc(dorm.id(), dorm.name(), dorm.code().value(), members));
        db.sql("""
                insert into dorms (id, invite_code, data) values (:id, :code, cast(:data as jsonb))
                on conflict (id) do update set invite_code = excluded.invite_code, data = excluded.data
                """)
                .param("id", dorm.id())
                .param("code", dorm.code().value())
                .param("data", data)
                .update();
        return dorm;
    }

    @Override
    public Optional<Dorm> findById(String id) {
        return one("select data::text from dorms where id = :id", "id", id);
    }

    @Override
    public Optional<Dorm> findByCode(InviteCode code) {
        return one("select data::text from dorms where invite_code = :code", "code", code.value());
    }

    @Override
    public Optional<Dorm> findByMember(UserId user) {
        return one("""
                select data::text from dorms
                where exists (select 1 from jsonb_array_elements(data->'members') as m where m->>'userId' = :user)
                """, "user", user.value());
    }

    @Override
    public void delete(String id) {
        db.sql("delete from dorms where id = :id").param("id", id).update();
    }

    private Optional<Dorm> one(String sql, String name, String value) {
        List<String> rows = db.sql(sql).param(name, value).query((rs, n) -> rs.getString(1)).list();
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        Doc d = json.readValue(rows.get(0), Doc.class);
        // The creator is rebuilt as a DormCreator, so creator-only rules still apply after a restart
        List<DormMember> members = new ArrayList<>();
        for (MemberDoc m : d.members()) {
            UserId user = new UserId(m.userId());
            members.add("CREATOR".equals(m.role()) ? new DormCreator(user, m.joinedAt()) : new DormMember(user, m.joinedAt()));
        }
        return Optional.of(new Dorm(d.id(), d.name(), new InviteCode(d.code()), members));
    }
}
