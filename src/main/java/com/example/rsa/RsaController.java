package com.example.rsa;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/rsa")
@CrossOrigin(origins = "*") // дозволяємо фронту звертатись
public class RsaController {

    private final RsaService rsaService;

    public RsaController(RsaService rsaService) {
        this.rsaService = rsaService;
    }

    // (а) видати відкритий ключ
    @GetMapping("/public")
    public Map<String, String> getPublicKey() {
        Map<String, String> resp = new HashMap<>();
        resp.put("e", rsaService.getE().toString());
        resp.put("n", rsaService.getN().toString());
        return resp;
    }

    // (б) прийняти шифротекст, розшифрувати, повернути відповідь
    @PostMapping("/message")
    public String receiveEncrypted(@RequestBody MessageRequest req) {
        String cipher = req.getCipher();
        String plain = rsaService.decrypt(cipher);
        return "Сервер розшифрував: " + plain;
    }
}
