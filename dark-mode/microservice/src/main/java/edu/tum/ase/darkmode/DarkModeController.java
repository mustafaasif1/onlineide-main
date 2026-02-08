package edu.tum.ase.darkmode;

import edu.tum.ase.darkmode.utils.TimeLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller which is responsible for toggling and fetching the dark-mode status.
 */
@RestController
public class DarkModeController {
    private static final String DARK_MODE_ROUTE = "/dark-mode";
    private static final String TOGGLE_ROUTE = DARK_MODE_ROUTE + "/toggle";

    private final TimeLimiter toggleLimiter = new TimeLimiter(3000);
    private boolean darkMode = false;

    /**
     * Toggles the dark-mode on and off depending on the current value in {@link #darkMode}.
     *
     * @return {@link ResponseEntity#ok()} when the request is successful, {@link ResponseEntity#status(int)}}
     * with 429 when on "cooldown".
     */
    @RequestMapping(path = TOGGLE_ROUTE, method = RequestMethod.GET)
    public ResponseEntity<Void> toggleDarkMode() {
        if(this.toggleLimiter.onCooldown()) {
            // 429 = Too many requests
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        this.darkMode = !this.darkMode;
        this.toggleLimiter.limit();
        return ResponseEntity.ok().build();
    }

    /**
     * @return The current status of the dark-mode.
     */
    @RequestMapping(path = DARK_MODE_ROUTE, method = RequestMethod.GET)
    public boolean fetchDarkMode() {
        return this.darkMode;
    }
}
