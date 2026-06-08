package com.inventory.service;

import com.inventory.dto.request.ProductRequest;
import com.inventory.dto.response.ProductResponse;
import com.inventory.entity.*;
import com.inventory.exception.*;
import com.inventory.repository.*;
import com.inventory.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock private ProductRepository productRepo;
    @Mock private CompanyRepository companyRepo;
    @Mock private CategoryRepository categoryRepo;
    @InjectMocks private ProductServiceImpl service;

    private Company company;
    private Product product;
    private ProductRequest req;

    @BeforeEach
    void setUp() {
        company = Company.builder().nit("900123456-1").name("TechCorp").build();
        product = Product.builder().id(1L).code("P001").name("Laptop")
            .priceCop(new BigDecimal("3000000")).company(company)
            .categories(Collections.emptyList()).active(true).build();
        req = new ProductRequest();
        req.setCode("P001"); req.setName("Laptop");
        req.setPriceCop(new BigDecimal("3000000"));
        req.setCompanyNit("900123456-1");
        req.setCategoryIds(Collections.emptyList());
    }

    @Test @DisplayName("create – success")
    void create_success() {
        when(productRepo.existsByCode("P001")).thenReturn(false);
        when(companyRepo.findById("900123456-1")).thenReturn(Optional.of(company));
        when(productRepo.save(any())).thenReturn(product);
        ProductResponse r = service.create(req);
        assertThat(r.getCode()).isEqualTo("P001");
        assertThat(r.getPriceCop()).isEqualByComparingTo(new BigDecimal("3000000"));
    }

    @Test @DisplayName("create – duplicate code throws BusinessException")
    void create_duplicateCode() {
        when(productRepo.existsByCode("P001")).thenReturn(true);
        assertThatThrownBy(() -> service.create(req)).isInstanceOf(BusinessException.class);
    }

    @Test @DisplayName("create – company not found throws ResourceNotFoundException")
    void create_companyNotFound() {
        when(productRepo.existsByCode(any())).thenReturn(false);
        when(companyRepo.findById("900123456-1")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.create(req)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test @DisplayName("delete – soft delete sets active=false")
    void delete_softDelete() {
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(productRepo.save(any())).thenReturn(product);
        service.delete(1L);
        verify(productRepo).save(argThat(p -> Boolean.FALSE.equals(p.getActive())));
    }

    @Test @DisplayName("findById – not found throws ResourceNotFoundException")
    void findById_notFound() {
        when(productRepo.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
