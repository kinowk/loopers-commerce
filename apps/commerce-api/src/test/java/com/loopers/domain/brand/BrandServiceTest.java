package com.loopers.domain.brand;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class BrandServiceTest {

    @Mock
    private BrandRepository brandRepository;

    @InjectMocks
    private BrandService brandService;

    @DisplayName("브랜드를 ID로 조회할 때, ")
    @Nested
    class GetBrand {

        @DisplayName("존재하는 브랜드이면, 해당 브랜드 정보를 반환한다.")
        @Test
        void returnsBrandResult_whenBrandExists() {
            // arrange
            Long brandId = 1L;
            Brand brand = Brand.of("루퍼스");
            given(brandRepository.findById(brandId)).willReturn(Optional.of(brand));

            // act
            BrandResult.GetBrand result = brandService.getBrand(brandId);

            // assert
            assertAll(
                    () -> assertThat(result.brandId()).isEqualTo(brand.getBrandId()),
                    () -> assertThat(result.name()).isEqualTo("루퍼스"),
                    () -> assertThat(result.createdAt()).isEqualTo(brand.getCreatedAt()),
                    () -> assertThat(result.updatedAt()).isEqualTo(brand.getUpdatedAt())
            );
        }

        @DisplayName("존재하지 않는 브랜드이면, NOT_FOUND 예외가 발생한다.")
        @Test
        void throwsNotFound_whenBrandDoesNotExist() {
            // arrange
            Long brandId = 999L;
            given(brandRepository.findById(brandId)).willReturn(Optional.empty());

            // act
            CoreException result = assertThrows(CoreException.class, () -> brandService.getBrand(brandId));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.NOT_FOUND);
        }
    }
}
