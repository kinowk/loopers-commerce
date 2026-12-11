package com.loopers.interfaces.api;

import com.loopers.domain.user.Gender;
import com.loopers.domain.user.User;
import com.loopers.infrastructure.user.UserJpaRepository;
import com.loopers.interfaces.api.user.UserRequest;
import com.loopers.interfaces.api.user.UserResponse;
import com.loopers.utils.DatabaseCleanUp;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserV1ApiE2ETest {

    private static final String ENDPOINT_JOIN = "/api/v1/users";
    private static final String ENDPOINT_ME = "/api/v1/users/me";
    private static final String USER_ID_HEADER = "X-USER-ID";

    private final TestRestTemplate testRestTemplate;
    private final UserJpaRepository userJpaRepository;
    private final DatabaseCleanUp databaseCleanUp;

    @Autowired
    public UserV1ApiE2ETest(
            TestRestTemplate testRestTemplate,
            UserJpaRepository userJpaRepository,
            DatabaseCleanUp databaseCleanUp
    ) {
        this.testRestTemplate = testRestTemplate;
        this.userJpaRepository = userJpaRepository;
        this.databaseCleanUp = databaseCleanUp;
    }

    @AfterEach
    void tearDown() {
        databaseCleanUp.truncateAllTables();
    }

    private User saveUser(String loginId) {
        return userJpaRepository.save(
                com.loopers.domain.user.User.of(loginId, "루퍼스", Gender.FEMALE, LocalDate.of(1995, 3, 15), "loopers@example.com")
        );
    }

    @DisplayName("POST /api/v1/users")
    @Nested
    class Join {

        private final ParameterizedTypeReference<ApiResponse<UserResponse.Join>> responseType = new ParameterizedTypeReference<>() {};

        private ResponseEntity<ApiResponse<UserResponse.Join>> join(UserRequest.Join request) {
            return testRestTemplate.exchange(ENDPOINT_JOIN, HttpMethod.POST, new HttpEntity<>(request), responseType);
        }

        @DisplayName("올바른 정보로 가입하면, 생성된 사용자 정보를 반환한다.")
        @Test
        void returnsUserInfo_whenJoinSucceeds() {
            // arrange
            UserRequest.Join request = new UserRequest.Join(
                    "loopers01", "루퍼스", Gender.MALE, LocalDate.of(1995, 3, 15), "loopers@example.com"
            );

            // act
            ResponseEntity<ApiResponse<UserResponse.Join>> response = join(request);

            // assert
            UserResponse.Join data = response.getBody().data();
            assertAll(
                    () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK),
                    () -> assertThat(data.userId()).isNotNull(),
                    () -> assertThat(data.loginId()).isEqualTo(request.loginId()),
                    () -> assertThat(data.name()).isEqualTo(request.name()),
                    () -> assertThat(data.gender()).isEqualTo(request.gender()),
                    () -> assertThat(data.birthDate()).isEqualTo(request.birthDate()),
                    () -> assertThat(data.email()).isEqualTo(request.email()),
                    () -> assertThat(data.createdAt()).isNotNull(),
                    () -> assertThat(userJpaRepository.existsByLoginId(request.loginId())).isTrue()
            );
        }

        @DisplayName("이미 사용 중인 ID로 가입하면, 409 CONFLICT 응답을 받는다.")
        @Test
        void returnsConflict_whenLoginIdAlreadyExists() {
            // arrange
            saveUser("loopers01");
            UserRequest.Join request = new UserRequest.Join(
                    "loopers01", "다른사람", Gender.MALE, LocalDate.of(2000, 1, 1), "other@example.com"
            );

            // act
            ResponseEntity<ApiResponse<UserResponse.Join>> response = join(request);

            // assert
            assertAll(
                    () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT),
                    () -> assertThat(userJpaRepository.count()).isEqualTo(1)
            );
        }

        @DisplayName("성별이 없으면, 400 BAD_REQUEST 응답을 받는다.")
        @Test
        void returnsBadRequest_whenGenderIsMissing() {
            // arrange
            UserRequest.Join request = new UserRequest.Join(
                    "loopers01", "루퍼스", null, LocalDate.of(1995, 3, 15), "loopers@example.com"
            );

            // act
            ResponseEntity<ApiResponse<UserResponse.Join>> response = join(request);

            // assert
            assertAll(
                    () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST),
                    () -> assertThat(userJpaRepository.count()).isZero()
            );
        }
    }

    @DisplayName("GET /api/v1/users/me")
    @Nested
    class GetUser {

        private final ParameterizedTypeReference<ApiResponse<UserResponse.GetUser>> responseType = new ParameterizedTypeReference<>() {};

        private ResponseEntity<ApiResponse<UserResponse.GetUser>> getMyInfo(HttpHeaders headers) {
            return testRestTemplate.exchange(ENDPOINT_ME, HttpMethod.GET, new HttpEntity<>(null, headers), responseType);
        }

        private HttpHeaders userIdHeader(Long userId) {
            HttpHeaders headers = new HttpHeaders();
            headers.set(USER_ID_HEADER, String.valueOf(userId));
            return headers;
        }

        @DisplayName("존재하는 사용자 ID를 주면, 해당 사용자 정보를 반환한다.")
        @Test
        void returnsMyInfo_whenUserExists() {
            // arrange
            User user = saveUser("loopers01");

            // act
            ResponseEntity<ApiResponse<UserResponse.GetUser>> response = getMyInfo(userIdHeader(user.getUserId()));

            // assert
            UserResponse.GetUser data = response.getBody().data();
            assertAll(
                    () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK),
                    () -> assertThat(data.userId()).isEqualTo(user.getUserId()),
                    () -> assertThat(data.loginId()).isEqualTo(user.getLoginId()),
                    () -> assertThat(data.name()).isEqualTo(user.getName()),
                    () -> assertThat(data.gender()).isEqualTo(user.getGender()),
                    () -> assertThat(data.birthDate()).isEqualTo(user.getBirthDate()),
                    () -> assertThat(data.email()).isEqualTo(user.getEmail())
            );
        }

        @DisplayName("존재하지 않는 사용자 ID를 주면, 404 NOT_FOUND 응답을 받는다.")
        @Test
        void returnsNotFound_whenUserDoesNotExist() {
            // act
            ResponseEntity<ApiResponse<UserResponse.GetUser>> response = getMyInfo(userIdHeader(-1L));

            // assert
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @DisplayName("탈퇴한 사용자 ID를 주면, 404 NOT_FOUND 응답을 받는다.")
        @Test
        void returnsNotFound_whenUserIsDeleted() {
            // arrange
            User user = saveUser("loopers01");
            user.delete();
            userJpaRepository.save(user);

            // act
            ResponseEntity<ApiResponse<UserResponse.GetUser>> response = getMyInfo(userIdHeader(user.getUserId()));

            // assert
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @DisplayName("X-USER-ID 헤더가 없으면, 400 BAD_REQUEST 응답을 받는다.")
        @Test
        void returnsBadRequest_whenUserIdHeaderIsMissing() {
            // act
            ResponseEntity<ApiResponse<UserResponse.GetUser>> response = getMyInfo(new HttpHeaders());

            // assert
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }
    }
}
