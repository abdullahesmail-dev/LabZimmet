package com.labzimmet;

import com.labzimmet.entity.AppUser;
import com.labzimmet.entity.Department;
import com.labzimmet.entity.Equipment;
import com.labzimmet.entity.EquipmentUnit;
import com.labzimmet.entity.Reservation;
import com.labzimmet.entity.University;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class AdminInventoryPageTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EntityManager entityManager;

    @Test
    void inventoryPageShowsEquipmentList() throws Exception {
        mvc.perform(get("/yonetim/ekipmanlar"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("class=\"adm-inventory\"")))
            .andExpect(content().string(containsString("id=\"admDepartment\"")))
            .andExpect(content().string(containsString("id=\"admEquipmentList\"")))
            .andExpect(content().string(not(containsString("id=\"admActiveLoansTitle\""))));
    }

    @Test
    void newEquipmentPageShowsCreateForm() throws Exception {
        mvc.perform(get("/yonetim/ekipmanlar/yeni"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("class=\"adm-create\"")))
            .andExpect(content().string(containsString("id=\"admEquipmentForm\"")))
            .andExpect(content().string(containsString("id=\"admEquipmentName\"")))
            .andExpect(content().string(not(containsString("id=\"admActiveLoansTitle\""))));
    }

    @Test
    @Transactional
    void dashboardShowsCheckedOutUnitAndReturnAction() throws Exception {
        University university = new University("Inventory Page University");
        Department department = new Department("Engineering", university);
        Equipment equipment = new Equipment("Oscilloscope", "Scope A", university, department);
        EquipmentUnit unit = new EquipmentUnit("PAGE-SCOPE-001", equipment);
        AppUser student = new AppUser("Page Test Student", "page@example.test", "test-hash", AppUser.Role.STUDENT);
        entityManager.persist(university);
        entityManager.persist(department);
        entityManager.persist(equipment);
        entityManager.persist(unit);
        entityManager.persist(student);

        LocalDate today = LocalDate.now();
        Reservation loan = new Reservation(student, equipment, today, today.plusDays(1));
        loan.approve(unit);
        loan.checkOut();
        entityManager.persist(loan);
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get("/yonetim"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("id=\"admActiveLoansTitle\"")))
            .andExpect(content().string(containsString(unit.getInventoryCode())))
            .andExpect(content().string(containsString("action=\"/yonetim/zimmet/" + loan.getId() + "/iade-al\"")));
    }
}
