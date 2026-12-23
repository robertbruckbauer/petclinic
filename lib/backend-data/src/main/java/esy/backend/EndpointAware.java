package esy.backend;

@SuppressWarnings("java:S1214")
public interface EndpointAware {

    /**
     * Path to the root page.
     */
    String ROOT_PATH = "/";

    /**
     * Path returning the version.
     */
    String HEALTHZ_PATH = "/healthz";

    /**
     * Base path of REST API requests.
     */
    String API_PATH = "/api";

    /**
     * Path of the contact collection resource.
     */
    String API_CONTACT = API_PATH + "/contact";

    /**
     * Path of the enum collection resource; append the discriminator.
     */
    String API_PICK = API_PATH + "/pick";

    /**
     * Path of the invoice collection resource.
     */
    String API_INVOICE = API_PATH + "/invoice";

    /**
     * Path of the location collection resource.
     */
    String API_LOCATION = API_PATH + "/location";

    /**
     * Path of the owner collection resource.
     */
    String API_OWNER = API_PATH + "/owner";

    /**
     * Path of the pet collection resource.
     */
    String API_PET = API_PATH + "/pet";

    /**
     * Path of the ping resource.
     */
    String API_PING = API_PATH + "/ping";

    /**
     * Path of the product collection resource.
     */
    String API_PRODUCT = API_PATH + "/product";

    /**
     * Path of the sale collection resource.
     */
    String API_SALE = API_PATH + "/sale";

    /**
     * Path of the vet collection resource.
     */
    String API_VET = API_PATH + "/vet";

    /**
     * Path of the visit collection resource.
     */
    String API_VISIT = API_PATH + "/visit";

    /**
     * Path to the landing page.
     */
    String HOME_PATH = "/home";

    /**
     * Path returning the version.
     */
    String VERSION_PATH = "/version";
}
