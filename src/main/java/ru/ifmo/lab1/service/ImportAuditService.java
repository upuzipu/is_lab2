package ru.ifmo.lab1.service;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import ru.ifmo.lab1.dao.ImportOperationDAO;
import ru.ifmo.lab1.model.ImportOperation;

import java.util.Date;


@Stateless
public class ImportAuditService {

    private static final String ANONYMOUS_USER = "anonymous";

    @Inject
    private ImportOperationDAO importOpDAO;

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public ImportOperation createSuccessfulRecord(String userId, int addedCount) {
        Date now = new Date();
        ImportOperation op = new ImportOperation(
            ImportOperation.Status.SUCCESS,
            userId != null ? userId : ANONYMOUS_USER,
            addedCount,
            now,
            now,
            null
        );
        return importOpDAO.create(op);
    }
}
