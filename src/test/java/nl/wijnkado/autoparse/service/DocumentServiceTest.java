package nl.wijnkado.autoparse.service;

import nl.wijnkado.autoparse.dto.OrderDto;
import nl.wijnkado.autoparse.dto.ProductDto;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DocumentServiceTest {

    @Test
    void doesNotNumberSameProductAcrossSeparateOrders() throws Exception {
        LocalDate deliveryDate = LocalDate.of(2027, 1, 5);
        OrderService orderService = mock(OrderService.class);
        ProductService productService = mock(ProductService.class);
        when(orderService.getProcessingOrdersByDeliveryDate(deliveryDate, deliveryDate))
                .thenReturn(List.of(order(1001L, deliveryDate), order(1002L, deliveryDate)));
        when(orderService.getDeliveryDate(any())).thenReturn(java.util.Optional.of(deliveryDate));
        ProductDto product = new ProductDto();
        product.setDescription("Testbeschrijving");
        when(productService.getProductById(anyLong())).thenReturn(product);

        Path documentPath = new DocumentService(orderService, productService)
                .generateOrdersDocument(deliveryDate, deliveryDate);
        try (XWPFDocument document = new XWPFDocument(Files.newInputStream(documentPath))) {
            List<String> paragraphs = document.getParagraphs().stream()
                    .map(p -> p.getText().trim())
                    .toList();
            assertTrue(paragraphs.contains("Order: 1001"));
            assertTrue(paragraphs.contains("Order: 1002"));
            assertTrue(paragraphs.stream().noneMatch(text -> text.contains(" van ")));
            assertEquals(2, paragraphs.stream().filter("test"::equals).count());
        } finally {
            Files.deleteIfExists(documentPath);
        }
    }

    @Test
    void numbersRepeatedProductWithinOneOrder() throws Exception {
        LocalDate deliveryDate = LocalDate.of(2027, 1, 5);
        OrderService orderService = mock(OrderService.class);
        ProductService productService = mock(ProductService.class);
        when(orderService.getProcessingOrdersByDeliveryDate(deliveryDate, deliveryDate))
                .thenReturn(List.of(order(1003L, deliveryDate, 2)));
        when(orderService.getDeliveryDate(any())).thenReturn(java.util.Optional.of(deliveryDate));
        when(productService.getProductById(anyLong())).thenReturn(new ProductDto());

        Path documentPath = new DocumentService(orderService, productService)
                .generateOrdersDocument(deliveryDate, deliveryDate);
        try (XWPFDocument document = new XWPFDocument(Files.newInputStream(documentPath))) {
            List<String> paragraphs = document.getParagraphs().stream()
                    .map(p -> p.getText().trim())
                    .toList();
            assertTrue(paragraphs.contains("1 van 2 · Order: 1003"));
            assertTrue(paragraphs.contains("2 van 2 · Order: 1003"));
        } finally {
            Files.deleteIfExists(documentPath);
        }
    }

    @Test
    void numbersDifferentProductsWithinOneOrderTogether() throws Exception {
        LocalDate deliveryDate = LocalDate.of(2027, 1, 5);
        OrderService orderService = mock(OrderService.class);
        ProductService productService = mock(ProductService.class);
        OrderDto order = order(1004L, deliveryDate);
        OrderDto.LineItem secondWine = new OrderDto.LineItem();
        secondWine.setName("Andere wijn");
        secondWine.setProductId(56L);
        secondWine.setQuantity(1);
        OrderDto.MetaData message = new OrderDto.MetaData();
        message.setKey("Persoonlijke boodschap");
        message.setValue("test");
        secondWine.setMetaData(List.of(message));
        order.setLineItems(List.of(order.getLineItems().getFirst(), secondWine));
        when(orderService.getProcessingOrdersByDeliveryDate(deliveryDate, deliveryDate))
                .thenReturn(List.of(order));
        when(orderService.getDeliveryDate(any())).thenReturn(java.util.Optional.of(deliveryDate));
        when(productService.getProductById(anyLong())).thenReturn(new ProductDto());

        Path documentPath = new DocumentService(orderService, productService)
                .generateOrdersDocument(deliveryDate, deliveryDate);
        try (XWPFDocument document = new XWPFDocument(Files.newInputStream(documentPath))) {
            List<String> paragraphs = document.getParagraphs().stream()
                    .map(p -> p.getText().trim())
                    .toList();
            assertTrue(paragraphs.contains("1 van 2 · Order: 1004"));
            assertTrue(paragraphs.contains("2 van 2 · Order: 1004"));
            assertTrue(paragraphs.contains("Dezelfde wijn"));
            assertTrue(paragraphs.contains("Andere wijn"));
        } finally {
            Files.deleteIfExists(documentPath);
        }
    }

    private OrderDto order(long id, LocalDate deliveryDate) {
        return order(id, deliveryDate, 1);
    }

    private OrderDto order(long id, LocalDate deliveryDate, int quantity) {
        OrderDto.MetaData date = new OrderDto.MetaData();
        date.setKey("delivery_date");
        date.setValue(deliveryDate.toString());
        OrderDto.MetaData message = new OrderDto.MetaData();
        message.setKey("Persoonlijke boodschap");
        message.setValue("test");

        OrderDto.Address address = new OrderDto.Address();
        address.setAddress1("Voorbeeldstraat 1");
        address.setPostcode("1234 AB");
        address.setCity("Utrecht");

        OrderDto.LineItem item = new OrderDto.LineItem();
        item.setName("Dezelfde wijn");
        item.setProductId(55L);
        item.setQuantity(quantity);
        item.setMetaData(List.of(message));

        OrderDto order = new OrderDto();
        order.setId(id);
        order.setStatus("processing");
        order.setShipping(address);
        order.setMetaData(List.of(date));
        order.setLineItems(List.of(item));
        return order;
    }
}
