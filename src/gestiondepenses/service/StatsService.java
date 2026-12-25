package gestiondepenses.service;

import gestiondepenses.model.Operation;
import gestiondepenses.model.OperationType;

import java.time.YearMonth;
import java.util.List;

public class StatsService {

    public double totalRevenus(List<Operation> ops) {
        return ops.stream()
                .filter(o -> o.getType() == OperationType.REVENU)
                .mapToDouble(Operation::getAmount)
                .sum();
    }

    public double totalDepenses(List<Operation> ops) {
        return ops.stream()
                .filter(o -> o.getType() == OperationType.DEPENSE)
                .mapToDouble(Operation::getAmount)
                .sum();
    }

    public double solde(List<Operation> ops) {
        return totalRevenus(ops) - totalDepenses(ops);
    }

    // optional (useful later for "monthly")
    public double totalRevenusMois(List<Operation> ops, YearMonth ym) {
        return ops.stream()
                .filter(o -> YearMonth.from(o.getDate()).equals(ym))
                .filter(o -> o.getType() == OperationType.REVENU)
                .mapToDouble(Operation::getAmount)
                .sum();
    }

    public double totalDepensesMois(List<Operation> ops, YearMonth ym) {
        return ops.stream()
                .filter(o -> YearMonth.from(o.getDate()).equals(ym))
                .filter(o -> o.getType() == OperationType.DEPENSE)
                .mapToDouble(Operation::getAmount)
                .sum();
    }
}
