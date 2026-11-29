package com.dormming.repository.jdbc;

import com.dormming.model.Bill;
import com.dormming.model.Money;
import com.dormming.model.UserId;
import com.dormming.repository.BillRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

/** Payment reminders in Postgres: id and owner as columns, the details as one JSON document. */
@Repository
@Profile("postgres")
public class JdbcBillRepository implements BillRepository {

    record Doc(String id, String owner, String name, long amountCentavos, LocalDate dueDate, boolean monthly, int day) {
    }

    private final JdbcClient db;
    private final ObjectMapper json;

    public JdbcBillRepository(JdbcClient db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    @Override
    public Bill save(Bill bill) {
        String data = json.writeValueAsString(new Doc(bill.id(), bill.owner().value(), bill.name(),
                bill.amount().centavos(), bill.dueDate(), bill.monthly(), bill.day()));
        db.sql("""
                insert into bills (id, owner_id, data) values (:id, :owner, cast(:data as jsonb))
                on conflict (id) do update set owner_id = excluded.owner_id, data = excluded.data
                """)
                .param("id", bill.id())
                .param("owner", bill.owner().value())
                .param("data", data)
                .update();
        return bill;
    }

    @Override
    public Optional<Bill> findById(String id) {
        List<Bill> rows = load("select data::text from bills where id = :id", "id", id);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    @Override
    public List<Bill> findByOwner(UserId owner) {
        return load("select data::text from bills where owner_id = :owner", "owner", owner.value());
    }

    @Override
    public void delete(String id) {
        db.sql("delete from bills where id = :id").param("id", id).update();
    }

    private List<Bill> load(String sql, String name, String value) {
        return db.sql(sql).param(name, value).query((rs, n) -> rs.getString(1)).list().stream().map(this::read).toList();
    }

    private Bill read(String data) {
        Doc d = json.readValue(data, Doc.class);
        return new Bill(d.id(), new UserId(d.owner()), d.name(), Money.ofCentavos(d.amountCentavos()), d.dueDate(),
                d.monthly(), d.day());
    }
}
