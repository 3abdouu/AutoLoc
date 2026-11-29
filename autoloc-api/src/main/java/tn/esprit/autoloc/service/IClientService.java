package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDetailsDTO;

import java.util.List;

public interface IClientService {

    Client createClient(Client client);

    Client getClientById(Long idClient);

    Client updateClient(Long idClient, Client client);

    void deleteClient(Long idClient);

    List<Client> getAllClients();

    // DTO statique : conversion manuelle Entité -> DTO
    ClientDetailsDTO getDetailsClient(Long idClient);

    List<ClientDetailsDTO> getDetailsClients();
}
