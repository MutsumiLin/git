package edu.green.common;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Only known UI routes forward to Vue; an unknown API must remain a 404. */
@Controller
public class SpaController {
    @GetMapping({"/", "/login", "/trips", "/wallet", "/catalog", "/orders", "/statistics", "/workspace", "/help"})
    public String index() { return "forward:/index.html"; }
}
