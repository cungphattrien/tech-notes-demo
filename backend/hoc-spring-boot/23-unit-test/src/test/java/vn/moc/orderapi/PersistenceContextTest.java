package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

// The persistence context from the inside: each test prints a marker, and the SQL log (turned on below) shows which statement runs when.
// TransactionTemplate opens a transaction inside the test, so we see clearly where it starts and ends.
@SpringBootTest(properties = {
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "logging.level.org.hibernate.SQL=DEBUG",
        "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=OFF"})
@Import(TestcontainersConfiguration.class)
class PersistenceContextTest {

    @Autowired
    OrderRepository orders;

    @Autowired
    EntityManager em;

    @Autowired
    EntityManagerFactory emf;

    @Autowired
    PlatformTransactionManager txManager;

    TransactionTemplate tx;
    TransactionTemplate readOnlyTx;
    Statistics statistics;

    @BeforeEach
    void setUp() {
        tx = new TransactionTemplate(txManager);
        readOnlyTx = new TransactionTemplate(txManager);
        readOnlyTx.setReadOnly(true);
        statistics = emf.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
    }

    static void moc(String ten) {
        System.out.println("===== " + ten);
    }

    // Read the real quantity in the table, in a new transaction (a new persistence context, not reusing the old object).
    int quantityInTable(long lineId) {
        return tx.execute(s -> em.find(OrderLine.class, lineId).getQuantity());
    }

    @Test
    void twoFindsInOneTransactionRunOneSqlStatement() {
        moc("one transaction, findById(3) twice");
        boolean sameObject = tx.execute(s -> orders.findById(3L).get() == orders.findById(3L).get());

        assertThat(sameObject).isTrue();
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void twoTransactionsGiveTwoSqlStatementsAndTwoObjects() {
        moc("no outer transaction, findById(3) twice");
        Order a = orders.findById(3L).get();     // each repository call has its own transaction
        Order b = orders.findById(3L).get();

        assertThat(a).isNotSameAs(b);
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
    }

    @Test
    void changingFieldIsWrittenWithoutSave() {
        moc("change quantity, no save call");
        long lineId = tx.execute(s -> {
            Order order = orders.findFull(10L).get();
            OrderLine line = order.getLines().get(0);
            order.changeQuantity(line.getId(), line.getQuantity() + 1);
            moc("leaving the lambda: the transaction is about to commit");
            return line.getId();
        });

        // 2 UPDATE statements: order_lines (quantity) and orders (updatedAt, updatedBy from auditing, the Specification lesson)
        assertThat(statistics.getEntityUpdateCount()).isEqualTo(2);
        assertThat(quantityInTable(lineId)).isGreaterThan(1);
    }

    @Test
    void assigningSameValueDoesNotUpdate() {
        moc("assign the same old value again");
        tx.executeWithoutResult(s -> {
            Order order = orders.findFull(11L).get();
            OrderLine line = order.getLines().get(0);
            order.changeQuantity(line.getId(), line.getQuantity());
        });

        assertThat(statistics.getEntityUpdateCount()).isZero();
    }

    @Test
    void jpqlQueryFlushesPendingChangesFirst() {
        moc("change quantity to 7 then run a JPQL query");
        int read = tx.execute(s -> {
            Order order = orders.findFull(12L).get();
            long lineId = order.getLines().get(0).getId();
            order.changeQuantity(lineId, 7);
            moc("before createQuery");
            return em.createQuery("select l.quantity from OrderLine l where l.id = :id", Integer.class)
                    .setParameter("id", lineId)
                    .getSingleResult();
        });

        assertThat(read).isEqualTo(7);    // the select sees the new value: the update ran before it
        assertThat(statistics.getFlushCount()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void readOnlyTransactionIgnoresChanges() {
        moc("readOnly transaction, change quantity to 9");
        long lineId = readOnlyTx.execute(s -> {
            Order order = orders.findFull(13L).get();
            long id = order.getLines().get(0).getId();
            order.changeQuantity(id, 9);
            return id;
        });

        assertThat(statistics.getEntityUpdateCount()).isZero();
        assertThat(quantityInTable(lineId)).isNotEqualTo(9);   // the change is lost silently, with no error
    }
}
