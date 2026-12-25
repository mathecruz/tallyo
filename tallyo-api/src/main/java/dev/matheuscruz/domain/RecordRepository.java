package dev.matheuscruz.domain;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.logging.Log;
import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class RecordRepository implements PanacheRepository<Record> {

    public List<AmountAndTypeOnly> getRecordsWithAmountAndTypeOnlyByUser(String userId) {
        Log.info("Getting balance for user ID: " + userId);
        return find("select r.amount, r.transaction from Record as r where userId = :userId",
                Parameters.with("userId", userId)).project(AmountAndTypeOnly.class).list();
    }

    public List<CategoryTotal> getExpensesByCategory(String userId) {
        return find("""
                select r.category, sum(r.amount) from Record as r
                where r.userId = :userId and r.transaction = :transaction
                group by r.category order by sum(r.amount) desc
                """, Parameters.with("userId", userId).and("transaction", Transactions.OUT))
                .project(CategoryTotal.class).list();
    }

}
