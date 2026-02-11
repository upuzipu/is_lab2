package ru.ifmo.lab1.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import ru.ifmo.lab1.model.Dragon;

@ApplicationScoped
public class DragonUpdateNotifier {
    public void notifyDragonCreated(Dragon dragon) {
        String json = buildDragonJson(dragon);
        DragonWebSocket.notifyChange("created", json);
    }

    public void notifyDragonUpdated(Dragon dragon) {
        String json = buildDragonJson(dragon);
        DragonWebSocket.notifyChange("updated", json);
    }

    public void notifyDragonDeleted(Integer id) {
        String json = "{\"id\":" + id + "}";
        DragonWebSocket.notifyChange("deleted", json);
    }

    private String buildDragonJson(Dragon dragon) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(dragon.getId()).append(",");
        sb.append("\"name\":\"").append(escapeJson(dragon.getName())).append("\",");
        sb.append("\"age\":").append(dragon.getAge());
        if (dragon.getType() != null) {
            sb.append(",\"type\":\"").append(dragon.getType()).append("\"");
        }
        if (dragon.getCharacter() != null) {
            sb.append(",\"character\":\"").append(dragon.getCharacter()).append("\"");
        }
        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

