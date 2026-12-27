package otus.api.services;

import static org.hamcrest.Matchers.oneOf;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.google.inject.Singleton;
import io.restassured.response.Response;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.function.Executable;

/** Запоминает успешные создания, включая неожиданные ответы в негативных тестах. */
@Singleton
public final class CreatedResources implements AutoCloseable {
    private final Map<String, Executable> deletions = new LinkedHashMap<>();

    Response created(Response response, Function<String, Response> delete) {
        if (response.statusCode() / 100 == 2) { // проверяем, что получили успешный код и запоминаем как удалить
            String id = response.jsonPath().getString("id");
            if (id == null || id.isBlank()) {
                throw new AssertionError("В ответе на создание отсутствует id для очистки");
            }
            deletions.put(id, () -> delete.apply(id).then().statusCode(oneOf(200, 204, 404)));
        }
        return response;
    }

    Response deleted(String id, Response response) {
        if (response.statusCode() / 100 == 2 || response.statusCode() == 404) {
            deletions.remove(id);
        }
        return response;
    }

    @Override
    public void close() {
        // Сначала удаляем подарки, затем списки. Ошибка одного удаления не прерывает остальные.
        assertAll("Очистка тестовых данных", List.copyOf(deletions.values()).reversed());
    }
}
