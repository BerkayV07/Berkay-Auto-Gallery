package com.berkay.auto_gallery;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ArabaService {

    private final ArabaRepository arabaRepository;

    public ArabaService(ArabaRepository arabaRepository) {
        this.arabaRepository = arabaRepository;
    }

    public List<Araba> tumArabalar() {
        return arabaRepository.findAll();
    }

    public void arabaKaydet(Araba araba) {
        arabaRepository.save(araba);
    }

    public void arabaSil(Long id) {
        arabaRepository.deleteById(id);
    }

    public Araba arabaBul(Long id) {
        return arabaRepository.findById(id).orElse(null);
    }
}