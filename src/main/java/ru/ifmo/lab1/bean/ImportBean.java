package ru.ifmo.lab1.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.model.file.UploadedFile;
import ru.ifmo.lab1.model.ImportOperation;
import ru.ifmo.lab1.service.ImportService;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Named
@ViewScoped
public class ImportBean implements Serializable {

    @Inject
    private ImportService importService;

    private UploadedFile file;
    private List<ImportOperation> importHistory = new ArrayList<>();
    private boolean isAdmin = true;
    private String currentUserId = "anonymous";

    public void importFile() {
        if (file == null || file.getContent() == null || file.getContent().length == 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Select a file", "Please select a JSON file to import"));
            return;
        }

        try {
            String json = new String(file.getContent(), StandardCharsets.UTF_8);
            ImportOperation result = importService.importFromJson(json, currentUserId != null ? currentUserId : "anonymous");
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Import completed",
                    "Added " + result.getAddedCount() + " dragon(s). Operation ID: " + result.getId()));
            file = null;
        } catch (Exception e) {
            String fullError = buildFullErrorMessage(e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Import failed — no objects added.", fullError));
        }
    }

    private static String buildFullErrorMessage(Throwable e) {
        StringBuilder sb = new StringBuilder();
        Throwable t = e;
        int level = 0;
        while (t != null && level < 10) {
            if (level > 0) sb.append("\n→ Caused by: ");
            sb.append(t.getClass().getSimpleName());
            if (t.getMessage() != null && !t.getMessage().isEmpty()) {
                sb.append(": ").append(t.getMessage());
            }
            t = t.getCause();
            level++;
        }
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String stack = sw.toString();
        int maxStackLen = 1500;
        if (stack.length() > maxStackLen) {
            stack = stack.substring(0, maxStackLen) + "\n... (обрезано)";
        }
        sb.append("\n\nStack trace:\n").append(stack);
        return sb.toString();
    }

    public void loadImportHistory() {
        importHistory = importService.getImportHistory(currentUserId, isAdmin);
    }

    public List<ImportOperation> getImportHistory() {
        return importHistory;
    }

    public UploadedFile getFile() {
        return file;
    }

    public void setFile(UploadedFile file) {
        this.file = file;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public String getCurrentUserId() {
        return currentUserId;
    }

    public void setCurrentUserId(String currentUserId) {
        this.currentUserId = currentUserId;
    }
}
