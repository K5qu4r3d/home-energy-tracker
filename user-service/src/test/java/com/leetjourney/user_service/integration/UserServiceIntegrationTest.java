package com.leetjourney.user_service.integration;

import com.leetjourney.user_service.dto.UserDto;
import com.leetjourney.user_service.entity.User;
import com.leetjourney.user_service.repository.UserRepository;
import com.leetjourney.user_service.test_support.MySqlTestContainersBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
public class UserServiceIntegrationTest extends MySqlTestContainersBase {
    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createUser_viaRestApi_persistsAndReturnsUser() {
        UserDto request = UserDto.builder()
                .name("Leet")
                .surname("Journey")
                .email("leetjourney@gmail.com")
                .address("123 Coding St")
                .alerting(true)
                .energyAlertingThreshold(2000.0)
                .build();

        EntityExchangeResult<UserDto> response = restTestClient.post()
                .uri("/api/v1/user")
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(UserDto.class)
                .returnResult();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getResponseBody()).isNotNull();
        assertThat(response.getResponseBody().name()).isEqualTo(request.name());
        assertThat(response.getResponseBody().surname()).isEqualTo(request.surname());
        assertThat(response.getResponseBody().address()).isEqualTo(request.address());
        assertThat(response.getResponseBody().email()).isEqualTo(request.email());
        assertThat(response.getResponseBody().alerting()).isTrue();
        assertThat(response.getResponseBody().energyAlertingThreshold())
                .isEqualTo(request.energyAlertingThreshold());

        EntityExchangeResult<UserDto> loaded = restTestClient.get()
                .uri("/api/v1/user/{id}", response.getResponseBody().id())
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserDto.class)
                .returnResult();

        assertThat(loaded.getStatus()).isEqualTo(HttpStatus.OK);
        assertThat(loaded.getResponseBody()).isNotNull();
        assertThat(loaded.getResponseBody().email())
                .isEqualTo(response.getResponseBody().email());
    }

    @Test
    void saveUser_viaRepository_roundTripsThroughMysql() {
        User saved = userRepository.save(User.builder()
                .name("Grace")
                .surname("Hopper")
                .email("grace.it@example.com")
                .address("2 Compiler Way")
                .alerting(false)
                .energyAlertingThreshold(900.0)
                .build());

        assertThat(saved.getId()).isNotNull();

        User fromDb = userRepository.findById(saved.getId()).orElseThrow();
        assertThat(fromDb.getEmail()).isEqualTo("grace.it@example.com");
        assertThat(fromDb.getName()).isEqualTo("Grace");
        assertThat(fromDb.isAlerting()).isFalse();
        assertThat(fromDb.getEnergyAlertingThreshold()).isEqualTo(900.0);
    }

    @Test
    void updateUser_viaRestApi_persistsChanges() {
        UserDto createRequest = UserDto.builder()
                .name("Alan")
                .surname("Turing")
                .email("alan.update.it@example.com")
                .address("10 Bletchley Park")
                .alerting(true)
                .energyAlertingThreshold(500.0)
                .build();

        EntityExchangeResult<UserDto> response = restTestClient.post()
                .uri("/api/v1/user")
                .body(createRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(UserDto.class)
                .returnResult();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getResponseBody()).isNotNull();

        Long id = response.getResponseBody().id();

        UserDto updateRequest = UserDto.builder()
                .id(id)
                .name("Alan Mathison")
                .surname("Turing")
                .email("alan.update.it@example.com")
                .address("12 Wilmslow Rd")
                .alerting(false)
                .energyAlertingThreshold(750.0)
                .build();

        EntityExchangeResult<String> updateResponse = restTestClient.put()
                .uri("/api/v1/user/{id}", id)
                .body(updateRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult();

        assertThat(updateResponse.getStatus()).isEqualTo(HttpStatus.OK);

        EntityExchangeResult<UserDto> loaded = restTestClient.get()
                .uri("/api/v1/user/{id}", id)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserDto.class)
                .returnResult();

        assertThat(loaded.getStatus()).isEqualTo(HttpStatus.OK);
        assertThat(loaded.getResponseBody()).isNotNull();
        assertThat(loaded.getResponseBody().name()).isEqualTo(updateRequest.name());
        assertThat(loaded.getResponseBody().address()).isEqualTo(updateRequest.address());
        assertThat(loaded.getResponseBody().alerting()).isFalse();
        assertThat(loaded.getResponseBody().energyAlertingThreshold())
                .isEqualTo(updateRequest.energyAlertingThreshold());

    }

    @Test
    void deleteUser_viaRestApi_removesUser() {
        UserDto createRequest = UserDto.builder()
                .name("Edsger")
                .surname("Dijkstra")
                .email("edsger.delete.it@example.com")
                .address("3 Structured Programming Ln")
                .alerting(false)
                .energyAlertingThreshold(300.0)
                .build();

        EntityExchangeResult<UserDto> created = restTestClient.post()
                .uri("/api/v1/user")
                .body(createRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(UserDto.class)
                .returnResult();

        assertThat(created.getStatus()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getResponseBody()).isNotNull();

        Long id = created.getResponseBody().id();

        EntityExchangeResult<Void> deleteResponse = restTestClient.delete()
                .uri("/api/v1/user/{id}", id)
                .exchange()
                .expectStatus().isNoContent()
                .expectBody(Void.class)
                .returnResult();

        assertThat(deleteResponse.getStatus()).isEqualTo(HttpStatus.NO_CONTENT);

        EntityExchangeResult<UserDto> afterDelete = restTestClient.get()
                .uri("/api/v1/user/{id}", id)
                .exchange()
                .expectStatus().isNotFound()
                .returnResult(UserDto.class);
        assertThat(afterDelete.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
