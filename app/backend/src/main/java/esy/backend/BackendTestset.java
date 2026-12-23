package esy.backend;

import esy.api.owner.Owner;
import esy.api.pet.Pet;
import esy.api.vet.Vet;
import esy.api.visit.Visit;
import esy.api.pick.Pick;
import esy.api.contact.Contact;
import esy.api.invoice.Invoice;
import esy.api.location.Location;
import esy.api.product.Product;
import esy.api.sale.Sale;
import esy.backend.owner.OwnerRepository;
import esy.backend.pet.PetRepository;
import esy.backend.vet.VetRepository;
import esy.backend.visit.VisitRepository;
import esy.backend.pick.PickRepository;
import esy.backend.contact.ContactRepository;
import esy.backend.invoice.InvoiceRepository;
import esy.backend.location.LocationRepository;
import esy.backend.product.ProductRepository;
import esy.backend.sale.SaleRepository;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.function.Function.identity;

@Slf4j
@Component
@ConditionalOnProperty(name = "backend.testset.enabled", havingValue = "true", matchIfMissing = true)
public class BackendTestset implements CommandLineRunner {

    static final List<String> allLoremIpsum = List.of(
            "Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua.",
            "At vero eos et accusam et justo duo dolores et ea rebum.",
            "Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet.",
            "Magni accusantium labore et id quis provident.",
            "Consectetur impedit quisquam qui deserunt non rerum consequuntur eius.",
            "Quia atque aliquam sunt impedit voluptatum rerum assumenda nisi.",
            "Cupiditate quos possimus corporis quisquam exercitationem beatae."
    );

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private PickRepository pickRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private VetRepository vetRepository;

    @Autowired
    private VisitRepository visitRepository;

    @Override
    @Transactional
    public void run(final String... args) {
        if (ownerRepository.count() != 0) {
            return;
        }

        final var allPickSkill = createAllEnumSkill();
        allPickSkill.values().forEach(BackendTestset::logCreated);

        final var allPickSpecies = createAllEnumSpecies();
        allPickSpecies.values().forEach(BackendTestset::logCreated);

        final var allOwner = createAllOwner();
        allOwner.values().forEach(BackendTestset::logCreated);

        final var allPet = createAllPet(allOwner);
        allPet.values().forEach(BackendTestset::logCreated);

        final var allVet = createAllVet();
        allVet.values().forEach(BackendTestset::logCreated);

        final var allVisit = createAllVisit(allPet, allVet);
        allVisit.forEach(BackendTestset::logCreated);

        final var allLocation = createAllLocation();
        allLocation.values().forEach(BackendTestset::logCreated);

        final var allContact = createAllContact();
        allContact.values().forEach(BackendTestset::logCreated);

        final var allSale = createAllSale(allContact, allLocation);
        allSale.values().forEach(BackendTestset::logCreated);

        final var allProduct = createAllProduct(allSale);
        allProduct.forEach(BackendTestset::logCreated);

        final var allInvoice = createAllInvoice(allSale, allContact);
        allInvoice.forEach(BackendTestset::logCreated);
    }

    static <T> void logCreated(@NonNull final T value) {
        log.info("CREATED [{}]", value);
    }

    private Map<String, Pick> createAllEnumSkill() {
        return Stream.of(
                        Pick.fromJson("""
                                {
                                    "code": 0,
                                    "name":"Radiology",
                                    "text":"Radiology is the medical discipline that uses medical imaging to diagnose and treat diseases within the bodies of animals and humans"
                                }
                                """),
                        Pick.fromJson("""
                                {
                                    "code": 1,
                                    "name":"Dentistry",
                                    "text":"Dentistry is a branch of medicine that consists of the study, diagnosis, prevention, and treatment of diseases, disorders, and conditions of the oral cavity (the mouth)."
                                }
                                """),
                        Pick.fromJson("""
                                {
                                    "code": 2,
                                    "name":"Surgery",
                                    "text":"Surgery is the branch of medical practice that treats injuries, diseases, and deformities by the physical removal, repair, or readjustment of organs and tissues."
                                }
                                """))
                .map(e -> e.setArt("skill"))
                .map(pickRepository::save)
                .collect(Collectors.toMap(Pick::getName, identity()));
    }

    private Map<String, Pick> createAllEnumSpecies() {
        return Stream.of(
                        Pick.fromJson("""
                                {
                                    "code": 0,
                                    "name":"Cat",
                                    "text":"A cat (tax. felis catus) is a domestic species of a small carnivorous mammal."
                                }
                                """),
                        Pick.fromJson("""
                                {
                                    "code": 1,
                                    "name":"Dog",
                                    "text":"A dog (tax. canis familiaris) is a domesticated descendant of the wolf."
                                }
                                """),
                        Pick.fromJson("""
                                {
                                    "code": 2,
                                    "name":"Rat",
                                    "text":"A rat (tax. rattus) is a family of various medium-sized, long-tailed rodents."
                                }
                                """),
                        Pick.fromJson("""
                                {
                                    "code": 3,
                                    "name":"Pig",
                                    "text":"A pig (tax. sus domesticus) is an omnivorous, domesticated even-toed hoofed mammal."
                                }
                                """),
                        Pick.fromJson("""
                                {
                                    "code": 4,
                                    "name":"Bird",
                                    "text":"A bird (tax. aves) is a class of various feathered anmimals."
                                }
                                """))
                .map(e -> e.setArt("species"))
                .map(pickRepository::save)
                .collect(Collectors.toMap(Pick::getName, identity()));
    }

    private Map<String, Location> createAllLocation() {
        return Stream.of(
                        Location.fromJson("""
                                {
                                    "externalId":"POS-A"
                                }
                                """),
                        Location.fromJson("""
                                {
                                    "externalId":"POS-B"
                                }
                                """),
                        Location.fromJson("""
                                {
                                    "externalId":"POS-C"
                                }
                                """))
                .map(locationRepository::save)
                .collect(Collectors.toMap(Location::getExternalId, identity()));
    }

    private Map<String, Contact> createAllContact() {
        return Stream.of(
                        Contact.fromJson("""
                                {
                                    "name":"Max Mustermann",
                                    "title":"Dr.",
                                    "address":{
                                        "street":"Hauptstrasse 1",
                                        "zip":"5020",
                                        "city":"Salzburg",
                                        "country":"AT"
                                    }
                                }
                                """),
                        Contact.fromJson("""
                                {
                                    "name":"Mia Musterfrau",
                                    "title":"Mag.",
                                    "address":{
                                        "street":"Nebenstrasse 2",
                                        "zip":"1010",
                                        "city":"Wien",
                                        "country":"AT"
                                    }
                                }
                                """),
                        Contact.fromJson("""
                                {
                                    "name":"Tom Bombadil",
                                    "address":{
                                        "street":"Bag End",
                                        "zip":"1",
                                        "city":"Hobbiton",
                                        "country":"SH"
                                    }
                                }
                                """))
                .map(contactRepository::save)
                .collect(Collectors.toMap(Contact::getName, identity()));
    }

    private Map<String, Sale> createAllSale(final Map<String, Contact> allContact, final Map<String, Location> allLocation) {
        return Stream.of(
                        Sale.fromJson("""
                                {
                                    "externalId":"SALE-A1",
                                    "allLabel":["vip"],
                                    "allOption":[{"key":"channel","value":"shop"}]
                                }
                                """)
                                .setCustomer(allContact.get("Max Mustermann"))
                                .setPointOfSale(allLocation.get("POS-A")),
                        Sale.fromJson("""
                                {
                                    "externalId":"SALE-B2",
                                    "allLabel":["wholesale"]
                                }
                                """)
                                .setCustomer(allContact.get("Mia Musterfrau"))
                                .setPointOfSale(allLocation.get("POS-B")),
                        Sale.fromJson("""
                                {
                                    "externalId":"SALE-C3"
                                }
                                """)
                                .setCustomer(allContact.get("Tom Bombadil"))
                                .setPointOfSale(allLocation.get("POS-C")))
                .map(saleRepository::save)
                .collect(Collectors.toMap(Sale::getExternalId, identity()));
    }

    private List<Product> createAllProduct(final Map<String, Sale> allSale) {
        return Stream.of(
                        Product.fromJson("""
                                {
                                    "rank":0,
                                    "amount":1,
                                    "price":{"value":10.00,"currency":"EUR"},
                                    "priceLocal":{"value":10.00,"currency":"EUR"},
                                    "externalId":"PROD-A1"
                                }
                                """)
                                .setSale(allSale.get("SALE-A1")),
                        Product.fromJson("""
                                {
                                    "rank":1,
                                    "amount":2,
                                    "price":{"value":5.00,"currency":"EUR"},
                                    "priceLocal":{"value":5.50,"currency":"USD"},
                                    "externalId":"PROD-A2"
                                }
                                """)
                                .setSale(allSale.get("SALE-A1")),
                        Product.fromJson("""
                                {
                                    "rank":0,
                                    "amount":3,
                                    "price":{"value":7.50,"currency":"EUR"},
                                    "priceLocal":{"value":8.00,"currency":"CHF"},
                                    "externalId":"PROD-B1"
                                }
                                """)
                                .setSale(allSale.get("SALE-B2")))
                .map(productRepository::save)
                .toList();
    }

    private List<Invoice> createAllInvoice(final Map<String, Sale> allSale, final Map<String, Contact> allContact) {
        return Stream.of(
                        Invoice.fromJson("""
                                {
                                    "title":"2026-0001"
                                }
                                """)
                                .setSale(allSale.get("SALE-A1"))
                                .setRecipient(allContact.get("Max Mustermann")),
                        Invoice.fromJson("""
                                {
                                    "title":"2026-0002"
                                }
                                """)
                                .setSale(allSale.get("SALE-B2"))
                                .setRecipient(allContact.get("Max Mustermann")))
                .map(invoiceRepository::save)
                .toList();
    }
    private Map<String, Owner> createAllOwner() {
        return Stream.of(
                        Owner.fromJson("""
                                {
                                    "name":"Thomas Mann",
                                    "title":"Mr.",
                                    "address":"110 W. Liberty St.",
                                    "contact":"+43 660 5551023"
                                }
                                """),
                        Owner.fromJson("""
                                {
                                    "name":"Stefan Zweig",
                                    "title":"Mr.",
                                    "address":"638 Cardinal Ave.",
                                    "contact":"+43 660 5551749"
                                }
                                """),
                        Owner.fromJson("""
                                {
                                    "name":"Wolfgang A. Mozart",
                                    "title":"Mr.",
                                    "address":"2387 S. Fair Way",
                                    "contact":"+43 660 5552765"
                                }
                                """),
                        Owner.fromJson("""
                                {
                                    "name":"Arthur Conan Doyle",
                                    "title":"Mr.",
                                    "address":"1450 Oak Blvd.",
                                    "contact":"+43 660 5555387"
                                }
                                """))
                .map(ownerRepository::save)
                .collect(Collectors.toMap(Owner::getName, identity()));
    }

    private Map<String, Pet> createAllPet(final Map<String, Owner> allOwner) {
        return Stream.of(
                        Pet.fromJson("""
                                        {
                                            "name":"Tom",
                                            "born":"2021-04-01",
                                            "species":"Cat"
                                        }
                                        """)
                                .setOwner(allOwner.get("Thomas Mann")),
                        Pet.fromJson("""
                                        {
                                            "name":"Odi",
                                            "born":"2021-04-02",
                                            "species":"Dog"
                                        }
                                        """)
                                .setOwner(allOwner.get("Thomas Mann")),
                        Pet.fromJson("""
                                        {
                                            "name":"Fox",
                                            "born":"2021-04-03",
                                            "species":"Rat"
                                        }
                                        """)
                                .setOwner(allOwner.get("Stefan Zweig")))
                .map(petRepository::save)
                .collect(Collectors.toMap(Pet::getName, identity()));
    }

    private Map<String, Vet> createAllVet() {
        return Stream.of(
                        Vet.fromJson("""
                                {
                                    "name":"Graham Chapman",
                                    "allSkill":["Surgery","Radiology"]
                                }
                                """),
                        Vet.fromJson("""
                                {
                                    "name":"John Cleese",
                                    "allSkill":["Surgery"]
                                }
                                """),
                        Vet.fromJson("""
                                {
                                    "name":"Terry Gilliam",
                                    "allSkill":["Dentistry","Radiology"]
                                }
                                """),
                        Vet.fromJson("""
                                {
                                    "name":"Eric Idle",
                                    "allSkill":["Dentistry"]
                                }
                                """),
                        Vet.fromJson("""
                                {
                                    "name":"Terry Jones",
                                    "allSkill":[]
                                }
                                """))
                .map(vetRepository::save)
                .collect(Collectors.toMap(Vet::getName, identity()));
    }

    private List<Visit> createAllVisit(Map<String, Pet> allPet, Map<String, Vet> allVet) {
        return Stream.of(
                        Visit.fromJson("""
                                        {
                                            "date":"2021-04-21",
                                            "text":"%s"
                                        }
                                        """.formatted(allLoremIpsum.get(0)))
                                .setPet(allPet.get("Tom"))
                                .setVet(allVet.get("Graham Chapman")),
                        Visit.fromJson("""
                                        {
                                            "date":"2021-04-21",
                                            "text":"%s"
                                        }
                                        """.formatted(allLoremIpsum.get(1)))
                                .setPet(allPet.get("Odi"))
                                .setVet(allVet.get("Graham Chapman")),
                        Visit.fromJson("""
                                        {
                                            "date":"2021-04-22",
                                            "text":"%s"
                                        }
                                        """.formatted(allLoremIpsum.get(2)))
                                .setPet(allPet.get("Odi"))
                                .setVet(allVet.get("John Cleese")),
                        Visit.fromJson("""
                                        {
                                            "date":"2021-04-23",
                                            "text":"%s"
                                        }
                                        """.formatted(allLoremIpsum.get(3)))
                                .setPet(allPet.get("Odi"))
                                .setVet(allVet.get("Terry Gilliam")),
                        Visit.fromJson("""
                                        {
                                            "date":"2021-04-24",
                                            "text":"%s"
                                        }
                                        """.formatted(allLoremIpsum.get(4)))
                                .setPet(allPet.get("Odi"))
                                .setVet(allVet.get("Eric Idle")),
                        Visit.fromJson("""
                                        {
                                            "date":"2021-04-24",
                                            "text":"%s"
                                        }
                                        """.formatted(allLoremIpsum.get(5)))
                                .setPet(allPet.get("Fox"))
                                .setVet(allVet.get("Terry Jones"))
                )
                .map(visitRepository::save)
                .collect(Collectors.toList());
    }
}
