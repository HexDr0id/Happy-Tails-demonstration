package com.happytails.springserver.service;

import com.happytails.springserver.dto.PetDTO;
import com.happytails.springserver.mapper.PetMapperImpl;
import com.happytails.springserver.repository.PetRepository;
import com.happytails.springserver.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PetService {
    private final UsersRepository usersRepository;
    private final PetRepository petRepository;
    private final PetMapperImpl petMapper;

    public PetDTO uploadPetPhoto(MultipartFile photo, Long petId) throws IOException {
        var pet = petRepository.findById(petId).get();
        if (!photo.isEmpty()) {
            StringBuilder saveLocation = new StringBuilder(System.getProperty("user.dir"));
            saveLocation.append("/src/main/resources/uploaded/images/pets");
            var file = new File(saveLocation.toString());
            if (!file.exists()) {
                file.mkdir();
            }
            saveLocation.append("/");
            saveLocation.append(petId);
            saveLocation.append(".");
            saveLocation.append(photo.getOriginalFilename().split("[.]")[1]);
            try {
                photo.transferTo(new File(saveLocation.toString()));
            } catch (IOException e) {
                throw new IOException(e);
            }
            pet.setPhotoPath(saveLocation.toString());
            return petMapper.petToDto(petRepository.save(pet));
        }
        return petMapper.petToDto(pet);
    }

    public PetDTO savePet(PetDTO petDTO) {
        var pet = petMapper.dtoToPet(petDTO);
        return petMapper.petToDto(petRepository.save(pet));
    }

    public List<PetDTO> getAllPets(String username) {
        var customer = usersRepository.findByUsername(username).getCustomer();
        return customer
                .getPetList()
                .stream()
                .map(petMapper::petToDto)
                .collect(Collectors.toList());
    }

    public void deletePet(PetDTO petDTO) {
        petRepository.delete(petMapper.dtoToPet(petDTO));
    }
}
