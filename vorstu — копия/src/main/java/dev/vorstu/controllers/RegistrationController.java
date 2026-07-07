package dev.vorstu.controllers;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import dev.vorstu.dto.RegistrationCsvRow;
import dev.vorstu.dto.RegistrationResponse;
import dev.vorstu.service.RegistrationService;
import dev.vorstu.utils.SecurityUtil;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;

@RestController
@RequestMapping("/api/registration")
public class RegistrationController {

    private final RegistrationService registrationService;
    private final SecurityUtil securityUtil;

    public RegistrationController(RegistrationService registrationService,
                                  SecurityUtil securityUtil) {
        this.registrationService = registrationService;
        this.securityUtil = securityUtil;
    }

    @PostMapping(value = "/upload-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RegistrationResponse> uploadCsv(@RequestParam("file") MultipartFile file) {
        // Проверяем права: только ADMIN
        if (!securityUtil.isAdmin()) {
            return ResponseEntity.status(403).build();
        }

        try (Reader reader = new InputStreamReader(file.getInputStream())) {
            // Парсим CSV
            CsvToBean<RegistrationCsvRow> csvToBean = new CsvToBeanBuilder<RegistrationCsvRow>(reader)
                    .withType(RegistrationCsvRow.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            List<RegistrationCsvRow> rows = csvToBean.parse();

            if (rows.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            RegistrationResponse response = registrationService.processCsvRows(rows);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/confirm")
    public ResponseEntity<String> confirmRegistration(@RequestParam("token") String token) {
        try {
            String result = registrationService.confirmRegistration(token);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}