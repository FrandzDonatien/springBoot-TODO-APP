package frandz.todoapp.controller.userController;


import frandz.todoapp.requests.PalindromeRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/avis-user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HomeController {

    @PreAuthorize("hasAuthority('ROLE_USER')")
    @GetMapping("/")
    public String home(){
        return "hello world";
    }

    @PreAuthorize("hasAuthority('ROLE_USER')")
    @PostMapping("/palendrom")
    public Boolean palindrome(@RequestBody PalindromeRequest request) {
        String valeur = request.getValeur();
        String reverse = new StringBuilder(valeur).reverse().toString();
        return valeur.equals(reverse);
    }

    @PostMapping("/palendrom2")
    public Boolean palindrome2(@RequestBody PalindromeRequest request) {
        String valeur = request.getValeur().trim().toLowerCase();
        String inverse = "";
        for (int i = valeur.length() - 1; i >= 0; i--) {
            inverse += valeur.charAt(i);
        }
        return valeur.equals(inverse);
    }

}
