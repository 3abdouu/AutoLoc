package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.TypeClient;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientDetailsDTO;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements IClientService {

    private final IClientRepository clientRepository;

    @Override
    @Transactional
    public Client createClient(Client client) {
        Regles.sansIdentifiant(client.getIdClient());
        valider(client);
        if (client.getDateInscription() == null) {
            client.setDateInscription(LocalDate.now());
        }
        if (client.getType() == null) {
            client.setType(TypeClient.PARTICULIER);
        }
        return clientRepository.save(client);
    }

    @Override
    @Transactional(readOnly = true)
    public Client getClientById(Long idClient) {
        return clientRepository.findById(idClient)
                .orElseThrow(() -> new ResourceNotFoundException("Client", idClient));
    }

    @Override
    @Transactional
    public Client updateClient(Long idClient, Client client) {
        Client existant = getClientById(idClient);
        valider(client);
        existant.setNom(client.getNom());
        existant.setPrenom(client.getPrenom());
        existant.setEmail(client.getEmail());
        existant.setTelephone(client.getTelephone());
        existant.setNumPermis(client.getNumPermis());
        if (client.getDateInscription() != null) {
            existant.setDateInscription(client.getDateInscription());
        }
        if (client.getType() != null) {
            existant.setType(client.getType());
        }
        return clientRepository.save(existant);
    }

    @Override
    @Transactional
    public void deleteClient(Long idClient) {
        clientRepository.delete(getClientById(idClient));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDetailsDTO getDetailsClient(Long idClient) {
        Client client = getClientById(idClient);

        // Conversion Entité -> DTO
        return convertToDto(client);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDetailsDTO> getDetailsClients() {
        return getAllClients().stream()
                .map(this::convertToDto)
                .toList();
    }

    private ClientDetailsDTO convertToDto(Client client) {
        ClientDetailsDTO dto = new ClientDetailsDTO();
        dto.setNomComplet(client.getPrenom() + " " + client.getNom());
        dto.setEmail(client.getEmail());

        // Changement de la date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        dto.setDateInscription(client.getDateInscription().format(formatter));

        return dto;
    }

    private void valider(Client client) {
        Regles.texteObligatoire(client.getNom(), "nom");
        Regles.texteObligatoire(client.getPrenom(), "prenom");
        Regles.texteObligatoire(client.getEmail(), "email");
        Regles.texteObligatoire(client.getNumPermis(), "numPermis");
    }
}
