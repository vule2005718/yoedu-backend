package com.yoedu.backend.parent;

import com.yoedu.backend.parent.dto.CreateParentRequest;
import com.yoedu.backend.parent.dto.ParentResponse;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParentServiceTest {

    @Mock
    private ParentRepository parentRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ParentService parentService;

    @Test
    void shouldCreateParent() {
        CreateParentRequest request = new CreateParentRequest(
                "Nguyen Van Minh",
                "0905000001",
                "minh.parent@yoedu.vn",
                "Da Nang"
        );

        when(parentRepository.existsByPhone(request.phone()))
                .thenReturn(false);
        when(parentRepository.saveAndFlush(any(Parent.class)))
                .thenAnswer(invocation -> {
                    Parent parent = invocation.getArgument(0);
                    parent.setId(1L);
                    parent.setCreatedAt(LocalDateTime.now());
                    parent.setUpdatedAt(LocalDateTime.now());
                    return parent;
                });

        ParentResponse response = parentService.create(request);

        ArgumentCaptor<Parent> captor =
                ArgumentCaptor.forClass(Parent.class);

        verify(parentRepository).saveAndFlush(captor.capture());
        verify(entityManager).refresh(captor.getValue());

        assertEquals(1L, response.id());
        assertEquals(request.fullName(), response.fullName());
        assertEquals(request.phone(), response.phone());
        assertEquals(request.email(), response.email());
        assertEquals(request.address(), response.address());
    }

    @Test
    void shouldRejectDuplicateParentPhone() {
        CreateParentRequest request = new CreateParentRequest(
                "Nguyen Van Minh",
                "0905000001",
                null,
                null
        );

        when(parentRepository.existsByPhone(request.phone()))
                .thenReturn(true);

        assertThrows(
                DuplicateParentPhoneException.class,
                () -> parentService.create(request)
        );

        verify(parentRepository, never())
                .saveAndFlush(any(Parent.class));
    }
}
