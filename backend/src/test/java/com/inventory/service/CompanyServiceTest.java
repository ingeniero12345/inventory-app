package com.inventory.service;

import com.inventory.dto.request.CompanyRequest;
import com.inventory.dto.response.CompanyResponse;
import com.inventory.entity.Company;
import com.inventory.exception.BusinessException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.CompanyRepository;
import com.inventory.service.impl.CompanyServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CompanyService Unit Tests")
class CompanyServiceTest {

    @Mock private CompanyRepository repo;
    @InjectMocks private CompanyServiceImpl service;

    private Company company;
    private CompanyRequest req;

    @BeforeEach
    void setUp() {
        company = Company.builder().nit("900123456-1").name("TechCorp")
            .address("Bogotá").phone("+57 1 111 2222").build();
        req = new CompanyRequest();
        req.setNit("900123456-1"); req.setName("TechCorp");
        req.setAddress("Bogotá"); req.setPhone("+57 1 111 2222");

        SecurityContext ctx = mock(SecurityContext.class);
        Authentication auth = mock(Authentication.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        when(auth.getPrincipal()).thenReturn("anonymous");
        SecurityContextHolder.setContext(ctx);
    }

    @Test @DisplayName("create – success")
    void create_success() {
        when(repo.existsByNit(anyString())).thenReturn(false);
        when(repo.save(any())).thenReturn(company);
        CompanyResponse r = service.create(req);
        assertThat(r.getNit()).isEqualTo("900123456-1");
        verify(repo).save(any(Company.class));
    }

    @Test @DisplayName("create – duplicate NIT throws BusinessException")
    void create_duplicateNit() {
        when(repo.existsByNit("900123456-1")).thenReturn(true);
        assertThatThrownBy(() -> service.create(req)).isInstanceOf(BusinessException.class);
        verify(repo, never()).save(any());
    }

    @Test @DisplayName("findById – found")
    void findById_found() {
        when(repo.findById("900123456-1")).thenReturn(Optional.of(company));
        assertThat(service.findById("900123456-1").getNit()).isEqualTo("900123456-1");
    }

    @Test @DisplayName("findById – not found throws ResourceNotFoundException")
    void findById_notFound() {
        when(repo.findById("999")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById("999"))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test @DisplayName("findAll – returns page")
    void findAll_returnsPage() {
        when(repo.findAll(any(PageRequest.class))).thenReturn(new PageImpl<>(List.of(company)));
        var result = service.findAll(null, PageRequest.of(0,10));
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test @DisplayName("update – success")
    void update_success() {
        when(repo.findById("900123456-1")).thenReturn(Optional.of(company));
        when(repo.save(any())).thenReturn(company);
        CompanyResponse r = service.update("900123456-1", req);
        assertThat(r).isNotNull();
        verify(repo).save(any());
    }

    @Test @DisplayName("delete – success")
    void delete_success() {
        when(repo.findById("900123456-1")).thenReturn(Optional.of(company));
        doNothing().when(repo).delete(any());
        assertThatCode(() -> service.delete("900123456-1")).doesNotThrowAnyException();
        verify(repo).delete(company);
    }
}
