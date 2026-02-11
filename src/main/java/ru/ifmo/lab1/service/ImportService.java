package ru.ifmo.lab1.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import ru.ifmo.lab1.dao.DragonDAO;
import ru.ifmo.lab1.dao.ImportOperationDAO;
import ru.ifmo.lab1.dao.PersonDAO;
import ru.ifmo.lab1.dto.DragonImportDto;
import ru.ifmo.lab1.exception.UniquenessException;
import ru.ifmo.lab1.model.*;
import ru.ifmo.lab1.model.enums.Color;
import ru.ifmo.lab1.model.enums.DragonCharacter;
import ru.ifmo.lab1.websocket.DragonUpdateNotifier;

import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Stateless
public class ImportService {

    private static final Logger LOG = Logger.getLogger(ImportService.class.getName());
    private static final String ANONYMOUS_USER = "anonymous";

    @Inject
    private DragonDAO dragonDAO;

    @Inject
    private PersonDAO personDAO;

    @Inject
    private ImportOperationDAO importOpDAO;

    @Inject
    private DragonUpdateNotifier updateNotifier;

    @Inject
    private ImportAuditService auditService;

    @Inject
    private Validator validator;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ImportOperation importFromJson(String json, String userId) {
        String uid = userId != null ? userId : ANONYMOUS_USER;

        List<DragonImportDto> dtos;
        try {
            dtos = objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Файл не является корректным JSON: " + e.getMessage(), e);
        }
        if (dtos == null || dtos.isEmpty()) {
            throw new IllegalArgumentException("В файле нет данных для импорта. Ожидается непустой массив объектов.");
        }

        List<Dragon> dragons = new ArrayList<>();
        for (int i = 0; i < dtos.size(); i++) {
            Dragon dragon = mapDtoToDragon(dtos.get(i));
            validateDragon(dragon);
            dragons.add(dragon);
        }

        for (Dragon d : dragons) {
            checkUniquenessForImport(d);
            dragonDAO.createWithRelations(d);
            updateNotifier.notifyDragonCreated(d);
        }

        ImportOperation op = auditService.createSuccessfulRecord(uid, dragons.size());
        LOG.info("Import completed: " + dragons.size() + " dragons added, opId=" + op.getId());
        return op;
    }

    private Dragon mapDtoToDragon(DragonImportDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("В файле встречена пустая запись о драконе. Удалите пустые элементы массива.");
        }

        Coordinates coords = mapCoordinates(dto.getCoordinates());
        DragonCave cave = mapCave(dto.getCave());
        Person killer = mapPerson(dto.getKiller());
        DragonHead head = mapHead(dto.getHead());

        Dragon dragon = new Dragon();
        dragon.setName(dto.getName());
        dragon.setAge(dto.getAge());
        dragon.setCharacter(dto.getCharacter() != null ? dto.getCharacter() : DragonCharacter.GOOD);
        dragon.setType(dto.getType());
        dragon.setColor(dto.getColor());
        dragon.setCoordinates(coords);
        dragon.setCave(cave);
        dragon.setKiller(killer);
        dragon.setHead(head);
        dragon.setCreationDate(new Date());

        return dragon;
    }

    private Coordinates mapCoordinates(DragonImportDto.CoordinatesDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Для каждого дракона нужно указать координаты (поле coordinates).");
        }
        float x = dto.getX() != null ? dto.getX().floatValue() : 0;
        int y = dto.getY() != null ? dto.getY() : 0;
        return new Coordinates(x, y);
    }

    private DragonCave mapCave(DragonImportDto.CaveDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Для каждого дракона нужно указать пещеру (поле cave).");
        }
        Double depth = dto.getDepth();
        Integer treasures = dto.getNumberOfTreasures();
        if (depth == null) throw new IllegalArgumentException("У пещеры должна быть указана глубина (cave.depth).");
        if (treasures == null || treasures < 1) throw new IllegalArgumentException("У пещеры должно быть указано число сокровищ больше нуля (cave.numberOfTreasures).");
        return new DragonCave(depth, treasures);
    }

    private Person mapPerson(DragonImportDto.PersonDto dto) {
        if (dto == null) return null;

        DragonImportDto.LocationDto loc = dto.getLocation();
        if (loc == null) throw new IllegalArgumentException("У убийцы дракона (killer) должно быть указано местоположение (location).");

        Location location = new Location(
            loc.getX() != null ? loc.getX() : 0,
            loc.getY() != null ? loc.getY() : 0,
            loc.getZ() != null ? loc.getZ().floatValue() : 0
        );

        Number weightNum = dto.getWeight();
        if (weightNum == null) throw new IllegalArgumentException("У убийцы дракона (killer) должен быть указан вес (weight).");
        float weight = weightNum.floatValue();
        if (weight <= 0) throw new IllegalArgumentException("Вес убийцы дракона (killer.weight) должен быть больше нуля.");
        String passportId = dto.getPassportID();
        if (passportId == null || passportId.length() < 8) throw new IllegalArgumentException("Паспорт убийцы (killer.passportID) должен быть не короче 8 символов.");

        Person p = new Person();
        p.setName(dto.getName());
        p.setEyeColor(dto.getEyeColor());
        p.setHairColor(dto.getHairColor() != null ? dto.getHairColor() : Color.BLACK);
        p.setLocation(location);
        p.setHeight(dto.getHeight());
        p.setWeight(weight);
        p.setPassportID(passportId);
        return personDAO.findByPassportId(passportId).orElse(p);
    }

    private DragonHead mapHead(DragonImportDto.HeadDto dto) {
        if (dto == null || dto.getSize() == null) return null;

        DragonHead head = new DragonHead();
        head.setSize(dto.getSize());
        head.setEyesCount(dto.getEyesCount() != null ? dto.getEyesCount() : 0);
        return head;
    }

    /** Проверка ограничений уникальности (приложение, не БД) перед добавлением при импорте. */
    private void checkUniquenessForImport(Dragon d) {
        String name = d.getName();
        if (name != null && d.getCave() != null) {
            if (d.getCave().getId() != null) {
                if (dragonDAO.existsByNameAndCaveId(name, d.getCave().getId())) {
                    throw new UniquenessException("Импорт невозможен: в этой пещере уже есть дракон с именем \"" + name + "\". Измените имя или пещеру.");
                }
            } else {
                if (dragonDAO.existsByNameAndCaveAttributes(name, d.getCave().getDepth(), d.getCave().getNumberOfTreasures())) {
                    throw new UniquenessException("Импорт невозможен: дракон с именем \"" + name + "\" уже есть в пещере с такими же глубиной и числом сокровищ. Измените данные.");
                }
            }
        }
        if (d.getCoordinates() != null && dragonDAO.existsByCoordinates(d.getCoordinates().getX(), d.getCoordinates().getY())) {
            throw new UniquenessException("Импорт невозможен: в точке (" + d.getCoordinates().getX() + ", " + d.getCoordinates().getY() + ") уже есть дракон. Укажите другие координаты.");
        }
    }

    private void validateDragon(Dragon dragon) {
        Set<ConstraintViolation<Dragon>> violations = validator.validate(dragon);
        if (!violations.isEmpty()) {
            String msg = violations.stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining("; "));
            throw new IllegalArgumentException("Ошибка проверки данных дракона: " + msg);
        }

        if (dragon.getKiller() != null) {
            Set<ConstraintViolation<Person>> pViolations = validator.validate(dragon.getKiller());
            if (!pViolations.isEmpty()) {
                String msg = pViolations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
                throw new IllegalArgumentException("Ошибка проверки данных убийцы дракона: " + msg);
            }
        }
    }

    public List<ImportOperation> getImportHistory(String userId, boolean isAdmin) {
        if (isAdmin) {
            return importOpDAO.findAll();
        }
        return importOpDAO.findByUserId(userId != null && !userId.isBlank() ? userId : "anonymous");
    }
}
