package service;

import dao.ClientDao;
import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import impl.ClientDaoImpl;
import model.Client;
import model.Utilisateur;

import java.sql.SQLException;
import java.util.List;

public class ClientService {

    private final ClientDao clientDao;

    public ClientService(ClientDao clientDao) {
        this.clientDao = clientDao;
    }

    public ClientService() {
        this(new ClientDaoImpl());
    }

    public List<Client> listerClients() throws SQLException {
        return clientDao.findAll();
    }

    public List<Client> rechercherClients(String motCle) throws SQLException {
        if (motCle == null || motCle.isBlank()) {
            return clientDao.findAll();
        }
        return clientDao.rechercher(motCle);
    }

    public Client ajouterClient(Client client, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, SQLException {
        if (utilisateur == null) {
            throw new AuthentificationException("Vous devez être connecté pour ajouter un client.");
        }
        validerEtNettoyer(client);

        if (client.getEmail() != null && clientDao.findByEmail(client.getEmail()) != null) {
            throw new ValidationException("Un client utilise déjà l'email '" + client.getEmail() + "'.");
        }
        return clientDao.insert(client);
    }

    public void modifierClient(Client client, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null) {
            throw new AuthentificationException("Vous devez être connecté pour modifier un client.");
        }
        if (client == null || client.getIdClient() <= 0) {
            throw new ValidationException("Veuillez sélectionner un client à modifier.");
        }
        validerEtNettoyer(client);

        if (clientDao.findById(client.getIdClient()) == null) {
            throw new EntiteIntrouvableException("Client introuvable (ID=" + client.getIdClient() + ").");
        }
        if (client.getEmail() != null) {
            Client existant = clientDao.findByEmail(client.getEmail());
            if (existant != null && existant.getIdClient() != client.getIdClient()) {
                throw new ValidationException("Un autre client utilise déjà l'email '" + client.getEmail() + "'.");
            }
        }
        clientDao.update(client);
    }

    public void supprimerClient(int idClient, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estAdmin()) {
            throw new AuthentificationException("Action réservée à l'administrateur : suppression refusée.");
        }
        if (idClient <= 0) {
            throw new ValidationException("Veuillez sélectionner un client à supprimer.");
        }

        try {
            if (!clientDao.delete(idClient)) {
                throw new EntiteIntrouvableException("Client introuvable (ID=" + idClient + ").");
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new ValidationException("Impossible de supprimer ce client car il possède déjà des réservations.");
            }
            throw e;
        }
    }

    private void validerEtNettoyer(Client client) throws ValidationException {
        if (client == null) {
            throw new ValidationException("Les informations du client sont manquantes.");
        }
        if (client.getNom() == null || client.getNom().trim().length() < 2) {
            throw new ValidationException("Le nom du client doit contenir au moins 2 caractères.");
        }
        if (client.getNom().trim().length() > 80) {
            throw new ValidationException("Le nom du client ne doit pas dépasser 80 caractères.");
        }
        if (client.getPrenom() == null || client.getPrenom().trim().length() < 2) {
            throw new ValidationException("Le prénom du client doit contenir au moins 2 caractères.");
        }
        if (client.getPrenom().trim().length() > 80) {
            throw new ValidationException("Le prénom du client ne doit pas dépasser 80 caractères.");
        }

        String email = client.getEmail() != null ? client.getEmail().trim() : "";
        if (!email.isEmpty()) {
            if (!email.contains("@") || !email.contains(".")) {
                throw new ValidationException("L'adresse email est invalide.");
            }
            if (email.length() > 120) {
                throw new ValidationException("L'adresse email ne doit pas dépasser 120 caractères.");
            }
            client.setEmail(email);
        } else {
            client.setEmail(null);
        }

        String tel = client.getTelephone() != null ? client.getTelephone().trim() : "";
        if (tel.length() > 30) {
            throw new ValidationException("Le numéro de téléphone ne doit pas dépasser 30 caractères.");
        }

        client.setNom(client.getNom().trim());
        client.setPrenom(client.getPrenom().trim());
        client.setTelephone(tel);
    }
}
