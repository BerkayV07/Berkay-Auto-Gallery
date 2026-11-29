
package com.berkay.auto_gallery;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Controller
public class ArabaController {

    private final ArabaService arabaService;

    public ArabaController(ArabaService arabaService) {
        this.arabaService = arabaService;
    }

    @GetMapping("/")
    public String anaSayfa(Model model) {
        model.addAttribute("arabalar", arabaService.tumArabalar());
        return "index";
    }

    @GetMapping("/araba-ekle")
    public String arabaEkle(Model model) {
        model.addAttribute("araba", new Araba());
        return "araba-ekle";
    }

    @PostMapping("/araba-kaydet")
    public String arabaKaydet(
            @ModelAttribute Araba araba,
            @RequestParam("fotografDosyasi") MultipartFile fotografDosyasi
    ) throws IOException {

        if (!fotografDosyasi.isEmpty()) {
            araba.setFotograf(fotografKaydet(fotografDosyasi));
        }

        arabaService.arabaKaydet(araba);
        return "redirect:/";
    }

    @GetMapping("/araba-sil/{id}")
    public String arabaSil(@PathVariable Long id) {
        arabaService.arabaSil(id);
        return "redirect:/";
    }

    @GetMapping("/araba-duzenle/{id}")
    public String arabaDuzenle(@PathVariable Long id, Model model) {
        model.addAttribute("araba", arabaService.arabaBul(id));
        return "araba-ekle";
    }

    @PostMapping("/araba-guncelle")
    public String arabaGuncelle(
            @ModelAttribute Araba araba,
            @RequestParam("fotografDosyasi") MultipartFile fotografDosyasi
    ) throws IOException {

        Araba mevcutAraba = arabaService.arabaBul(araba.getId());

        if (!fotografDosyasi.isEmpty()) {
            araba.setFotograf(fotografKaydet(fotografDosyasi));
        } else {
            araba.setFotograf(mevcutAraba.getFotograf());
        }

        arabaService.arabaKaydet(araba);
        return "redirect:/";
    }

    private String fotografKaydet(MultipartFile dosya) throws IOException {

        String orijinalAd = dosya.getOriginalFilename();

        String uzanti = "";
        if (orijinalAd != null && orijinalAd.contains(".")) {
            uzanti = orijinalAd.substring(orijinalAd.lastIndexOf("."));
        }

        String dosyaAdi = UUID.randomUUID() + uzanti;

        Path klasor = Paths.get("uploads").toAbsolutePath();
        Files.createDirectories(klasor);

        Path hedef = klasor.resolve(dosyaAdi);
        Files.copy(dosya.getInputStream(), hedef,
                StandardCopyOption.REPLACE_EXISTING);

        return dosyaAdi;
    }

    @GetMapping("/uploads/{dosyaAdi:.+}")
    public ResponseEntity<Resource> fotografGoster(
            @PathVariable String dosyaAdi) throws IOException {

        Path dosyaYolu = Paths.get("uploads")
                .toAbsolutePath()
                .resolve(dosyaAdi)
                .normalize();

        if (!dosyaYolu.startsWith(Paths.get("uploads").toAbsolutePath().normalize())
                || !Files.exists(dosyaYolu)) {
            return ResponseEntity.notFound().build();
        }

        Resource kaynak = new UrlResource(dosyaYolu.toUri());

        MediaType tur = MediaTypeFactory.getMediaType(kaynak)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(tur)
                .body(kaynak);
    }
}
