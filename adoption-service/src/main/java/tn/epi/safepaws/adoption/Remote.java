package tn.epi.safepaws.adoption;

import feign.FeignException;
import java.util.function.Supplier;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Traduit les erreurs d'animal-service en réponses HTTP claires. */
final class Remote {
    private Remote() {}

    static <T> T call(Supplier<T> request) {
        try {
            return request.get();
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Animal inexistant");
        } catch (FeignException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Placement refusé par le refuge");
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "animal-service indisponible", e);
        }
    }
}
