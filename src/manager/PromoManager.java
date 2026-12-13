package manager;

import model.PromoCode;

import java.util.ArrayList;
import java.util.List;

public class PromoManager {

    private final List<PromoCode> promos = new ArrayList<>();

    public boolean addPromo(PromoCode promo) {
        if (promo == null || promo.getCode().trim().isEmpty()
                || findByCode(promo.getCode()) != null) {
            return false;
        }
        promos.add(promo);
        return true;
    }

    public PromoCode findByCode(String code) {
        if (code == null) {
            return null;
        }
        for (PromoCode promo : promos) {
            if (promo.getCode().equalsIgnoreCase(code.trim())) {
                return promo;
            }
        }
        return null;
    }

    public boolean validatePromo(String code) {
        PromoCode promo = findByCode(code);
        return promo != null && promo.isValid();
    }

    public boolean toggleActive(String code) {
        PromoCode promo = findByCode(code);
        if (promo == null) {
            return false;
        }
        promo.setActive(!promo.isActive());
        return true;
    }

    public List<PromoCode> getAllPromos() {
        return new ArrayList<>(promos);
    }
}
