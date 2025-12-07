package io.jr007.ThreePeopleInATable.service;

import io.jr007.ThreePeopleInATable.domain.Contact;
import io.jr007.ThreePeopleInATable.repository.ContactRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

import static io.jr007.ThreePeopleInATable.constant.Constant.PHOTO_DIRECTORY;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

@Service
@Slf4j
@Transactional(rollbackOn = Exception.class)
@RequiredArgsConstructor
public class ContactService {
    private final ContactRepository contactRepository;

    public Page<Contact> getAllContacts(int page, int size) {
        return contactRepository.findAll(PageRequest.of(page, size, Sort.by("name")));
    }

    public Contact getContact(String id) {
        return contactRepository.findById(id).orElseThrow(() -> new RuntimeException("Contact not found"));
    }

    public Contact createContact (Contact contact) {
        return contactRepository.save(contact);
    }

    public void deleteContact (String id) {
        // This was assignment
        // First get the contact to check if it exists and get photo info
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact with ID " + id + " not found"));

        // Delete the photo associated with that contact
        if (contact.getPhotoUrl() != null && !contact.getPhotoUrl().isEmpty()) {
            try {
                String filename = contact.getPhotoUrl().substring(contact.getPhotoUrl().lastIndexOf("/") + 1);
                Path photoPath = Paths.get(PHOTO_DIRECTORY).resolve(filename);
                Files.deleteIfExists(photoPath);
                log.info("Deleted photo file for contact ID: {}", id);
            } catch (IOException e) {
                log.warn("Failed to delete photo file for contact ID: {}, error: {}", id, e.getMessage());
                // Don't throw - we still want to delete the contact even if photo deletion fails
            }
        }
        contactRepository.deleteById(id);
        log.info("Deleted contact with ID: {}", id);
    }

    public String uploadPhoto(String id, MultipartFile file) {
        log.info("Saving picture for user ID: {}", id);
        Contact contact = getContact(id); // not this.getContact(id)?
        String photoUrl = photoFunction.apply(id, file);
        contact.setPhotoUrl(photoUrl);
        contactRepository.save(contact);
        return photoUrl;
    }

    private final Function<String, String> fileExtension = filename -> Optional.of(filename).filter(name -> name.contains("."))
            .map(name -> "." +
                    name.substring(filename.lastIndexOf(".") + 1))
            .orElse(".png");

    private final BiFunction<String, MultipartFile, String> photoFunction = (id, image) -> {

        String filename = id + fileExtension.apply(image.getOriginalFilename());
        try {
            Path fileStorageLocation = Paths.get(PHOTO_DIRECTORY).toAbsolutePath().normalize();
            if (!Files.exists(fileStorageLocation)) { Files.createDirectories(fileStorageLocation); }
            Files.copy(image.getInputStream(), fileStorageLocation.resolve(filename), REPLACE_EXISTING);
            return ServletUriComponentsBuilder
                    .fromCurrentContextPath()
                    .path("/contacts/image/" + filename)
                    .toUriString();

        } catch (Exception exception) {
            throw new RuntimeException("Unable to save image");
        }
    };
}
