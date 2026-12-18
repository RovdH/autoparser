package nl.wijnkado.autoparse.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderDto {

    private Long id;
    private String status;

    private Address shipping;

    private Address billing;

    private java.time.LocalDate deliveryDate;

    @JsonProperty("date_created")
    private String dateCreated;

    @JsonProperty("customer_note")
    private String customerNote;

    @JsonProperty("line_items")
    private List<LineItem> lineItems;

    @JsonProperty("meta_data")
    private List<MetaData> metaData;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Address getShipping() { return shipping; }
    public void setShipping(Address shipping) { this.shipping = shipping; }
    public Address getBilling() { return billing; }
    public void setBilling(Address billing) { this.billing = billing; }
    public java.time.LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(java.time.LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
    public String getDateCreated() { return dateCreated; }
    public void setDateCreated(String dateCreated) { this.dateCreated = dateCreated; }

    public String getCustomerNote() {
        return customerNote;
    }

    public void setCustomerNote(String customerNote) {
        this.customerNote = customerNote;
    }

    public List<LineItem> getLineItems() {
        return lineItems;
    }

    public void setLineItems(List<LineItem> lineItems) {
        this.lineItems = lineItems;
    }

    public List<MetaData> getMetaData() {
        return metaData;
    }

    public void setMetaData(List<MetaData> metaData) {
        this.metaData = metaData;
    }

    // ---- Nested classes ----

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LineItem {
        private String name;

        private Integer quantity;

        @JsonProperty("product_id")
        private Long productId;

        @JsonProperty("meta_data")
        private List<MetaData> metaData;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public List<MetaData> getMetaData() {
            return metaData;
        }

        public void setMetaData(List<MetaData> metaData) {
            this.metaData = metaData;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Address {
        private String firstName;
        private String lastName;
        private String address1;
        private String address2;
        private String postcode;
        private String city;
        public String getFirstName() { return firstName; }
        @JsonProperty("first_name") public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        @JsonProperty("last_name") public void setLastName(String lastName) { this.lastName = lastName; }
        public String getAddress1() { return address1; }
        @JsonProperty("address_1") public void setAddress1(String address1) { this.address1 = address1; }
        public String getAddress2() { return address2; }
        @JsonProperty("address_2") public void setAddress2(String address2) { this.address2 = address2; }
        public String getPostcode() { return postcode; }
        public void setPostcode(String postcode) { this.postcode = postcode; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MetaData {
        private String key;
        private Object value;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public Object getValue() {
            return value;
        }

        public void setValue(Object value) {
            this.value = value;
        }
    }
}
