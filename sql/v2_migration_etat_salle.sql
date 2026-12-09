-- =============================================================================
-- CINETRACK V2 - MIGRATION : ÉTAT DES SALLES (DISPONIBLE / EN_MAINTENANCE)
-- Ajout examen : empêcher la programmation de séances dans les salles en maintenance
-- Note : ce script complète la base sans modifier les scripts SQL initiaux.
-- =============================================================================

-- 1. Ajout de la colonne 'etat' sur la table 'salles'
ALTER TABLE salles
    ADD COLUMN IF NOT EXISTS etat VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE'
        CHECK (etat IN ('DISPONIBLE', 'EN_MAINTENANCE'));

-- 2. Mise à jour de la fonction trigger fn_verifier_conflit_seance()
--    pour bloquer également la création ou le déplacement d'une séance dans une salle en maintenance
CREATE OR REPLACE FUNCTION fn_verifier_conflit_seance()
RETURNS TRIGGER AS $$
DECLARE
    v_duree_nouvelle INT;
    v_capacite_salle INT;
    v_etat_salle     VARCHAR(20);
    v_conflit_id     INT;
    v_conflit_titre  VARCHAR(100);
    v_conflit_heure  TIME;
BEGIN
    SELECT duree INTO v_duree_nouvelle FROM films WHERE id_film = NEW.id_film;
    SELECT capacite, etat INTO v_capacite_salle, v_etat_salle FROM salles WHERE id_salle = NEW.id_salle;

    -- Ajout : interdit la programmation d'une séance dans une salle en maintenance
    -- (autorise les simples mises à jour de places_dispo lors d'une réservation/annulation)
    IF v_etat_salle = 'EN_MAINTENANCE' AND (
        TG_OP = 'INSERT'
        OR NEW.id_salle <> OLD.id_salle
        OR NEW.date_seance <> OLD.date_seance
        OR NEW.heure <> OLD.heure
    ) THEN
        RAISE EXCEPTION 'Salle en maintenance : impossible de programmer une séance dans cette salle.';
    END IF;

    IF TG_OP = 'INSERT' AND (NEW.places_dispo IS NULL OR NEW.places_dispo > v_capacite_salle) THEN
        NEW.places_dispo := v_capacite_salle;
    END IF;

    SELECT s.id_seance, f.titre, s.heure
    INTO v_conflit_id, v_conflit_titre, v_conflit_heure
    FROM seances s
    JOIN films f ON f.id_film = s.id_film
    WHERE s.id_salle = NEW.id_salle
      AND s.date_seance = NEW.date_seance
      AND (TG_OP = 'INSERT' OR s.id_seance <> NEW.id_seance)
      AND (NEW.heure < (s.heure + (f.duree || ' minutes')::INTERVAL)::TIME)
      AND (s.heure < (NEW.heure + (v_duree_nouvelle || ' minutes')::INTERVAL)::TIME)
    LIMIT 1;

    IF v_conflit_id IS NOT NULL THEN
        RAISE EXCEPTION 'Conflit de planification dans cette salle : chevauchement avec la séance #% (%) prévue à %.',
            v_conflit_id, v_conflit_titre, v_conflit_heure;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
