package com.rocs.rc.ohs.app.facade.consultation.impl;

import com.rocs.rc.ohs.app.facade.consultation.ConsultationFacade;
import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.data.dao.consultation.ConsultationDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the filtering in {@link ConsultationFacadeImpl}.
 */
@ExtendWith(MockitoExtension.class)
class ConsultationFacadeImplFilterTest {

    @Mock
    private ConsultationDao consultationDao;

    private ConsultationFacade consultationFacade;

    @BeforeEach
    void setUp() {
        consultationFacade = new ConsultationFacadeImpl(consultationDao);
    }

    @Test
    void findsConsultationsByPatientId() {
        List<Consultation> expected = List.of(new Consultation());
        when(consultationDao.findConsultationsByPatientId("patient-1"))
                .thenReturn(expected);

        List<Consultation> actual =
                consultationFacade.findConsultationsByPatientId("patient-1");

        assertSame(expected, actual);
        verify(consultationDao).findConsultationsByPatientId("patient-1");
        verifyNoMoreInteractions(consultationDao);
    }
}
