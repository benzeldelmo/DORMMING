package com.dormming.repository.jdbc;

import com.dormming.model.Category;
import com.dormming.model.Money;
import com.dormming.model.Payment;
import com.dormming.model.SharedExpense;
import com.dormming.model.Transaction;
import com.dormming.model.UserId;
import com.dormming.model.split.ReceiptItem;
import com.dormming.model.split.SplitType;
import com.dormming.repository.TransactionRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

/**
 * Shared expenses and payments in Postgres. Each row has its dorm and kind as columns; the amounts,
 * shares and receipt items are one JSON document (money stays in whole centavos).
 */
@Repository
@Profile("postgres")
public class JdbcTransactionRepository implements TransactionRepository {

    private static final String SHARED = "SHARED";
    private static final String PAYMENT = "PAYMENT";

    record ItemDoc(String name, long priceCentavos, List<String> sharers) {
    }

    record Doc(String id, String dormId, String kind, long amountCentavos, LocalDate date, String createdBy,
            String note, Instant createdAt, String category, String payer, Map<String, Long> shares,
            String splitType, List<ItemDoc> items, long extrasCentavos, String from, String to) {
    }

    private final JdbcClient db;
    private final ObjectMapper json;

    public JdbcTransactionRepository(JdbcClient db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    @Override
    public Transaction save(Transaction t) {
        Doc doc;
        String kind;
        if (t instanceof SharedExpense s) {
            kind = SHARED;
            Map<String, Long> shares = new LinkedHashMap<>();
            s.shares().forEach((user, money) -> shares.put(user.value(), money.centavos()));
            List<ItemDoc> items = s.items().stream()
                    .map(i -> new ItemDoc(i.name(), i.price().centavos(), i.sharers().stream().map(UserId::value).toList()))
                    .toList();
            doc = new Doc(t.id(), t.dormId(), kind, t.amount().centavos(), t.date(), t.createdBy().value(), t.note(),
                    t.createdAt(), s.category().name(), s.payer().value(), shares, s.splitType().name(), items,
                    s.extras().centavos(), null, null);
        } else if (t instanceof Payment p) {
            kind = PAYMENT;
            doc = new Doc(t.id(), t.dormId(), kind, t.amount().centavos(), t.date(), t.createdBy().value(), t.note(),
                    t.createdAt(), null, null, null, null, List.of(), 0, p.from().value(), p.to().value());
        } else {
            throw new IllegalArgumentException("Unknown kind of record: " + t.getClass().getSimpleName());
        }
        db.sql("""
                insert into transactions (id, dorm_id, kind, data) values (:id, :dorm, :kind, cast(:data as jsonb))
                on conflict (id) do update set dorm_id = excluded.dorm_id, kind = excluded.kind, data = excluded.data
                """)
                .param("id", t.id())
                .param("dorm", t.dormId())
                .param("kind", kind)
                .param("data", json.writeValueAsString(doc))
                .update();
        return t;
    }

    @Override
    public Optional<Transaction> findById(String id) {
        List<Transaction> rows = load("select data::text from transactions where id = :id", "id", id);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    @Override
    public void delete(String id) {
        db.sql("delete from transactions where id = :id").param("id", id).update();
    }

    @Override
    public List<SharedExpense> sharedByDorm(String dormId) {
        return load("select data::text from transactions where dorm_id = :dorm and kind = :kind", "dorm", dormId, SHARED)
                .stream().filter(SharedExpense.class::isInstance).map(SharedExpense.class::cast).toList();
    }

    @Override
    public List<Payment> paymentsByDorm(String dormId) {
        return load("select data::text from transactions where dorm_id = :dorm and kind = :kind", "dorm", dormId, PAYMENT)
                .stream().filter(Payment.class::isInstance).map(Payment.class::cast).toList();
    }

    private List<Transaction> load(String sql, String name, String value) {
        return db.sql(sql).param(name, value).query((rs, n) -> rs.getString(1)).list().stream().map(this::read).toList();
    }

    private List<Transaction> load(String sql, String n1, String v1, String kind) {
        return db.sql(sql).param(n1, v1).param("kind", kind).query((rs, n) -> rs.getString(1)).list()
                .stream().map(this::read).toList();
    }

    private Transaction read(String data) {
        Doc d = json.readValue(data, Doc.class);
        Money amount = Money.ofCentavos(d.amountCentavos());
        UserId createdBy = new UserId(d.createdBy());
        if (SHARED.equals(d.kind())) {
            Map<UserId, Money> shares = new LinkedHashMap<>();
            d.shares().forEach((user, centavos) -> shares.put(new UserId(user), Money.ofCentavos(centavos)));
            List<ReceiptItem> items = d.items().stream()
                    .map(i -> new ReceiptItem(i.name(), Money.ofCentavos(i.priceCentavos()),
                            i.sharers().stream().map(UserId::new).toList()))
                    .toList();
            return new SharedExpense(d.id(), d.dormId(), createdBy, amount, d.date(), d.note(),
                    Category.valueOf(d.category()), new UserId(d.payer()), shares, SplitType.valueOf(d.splitType()),
                    items, Money.ofCentavos(d.extrasCentavos()), d.createdAt());
        }
        return new Payment(d.id(), d.dormId(), new UserId(d.from()), new UserId(d.to()), amount, d.date(), d.note(),
                d.createdAt());
    }
}
