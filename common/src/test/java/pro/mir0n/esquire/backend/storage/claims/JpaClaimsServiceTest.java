package pro.mir0n.esquire.backend.storage.claims;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.backend.jpa.access.EsqAccessProfileJpa;
import pro.mir0n.esquire.backend.jpa.access.EsqRoleJpa;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JpaClaimsServiceTest {

    private final JpaClaimsRepository repository = mock(JpaClaimsRepository.class);
    private final JpaClaimsService service = new JpaClaimsService(repository);

    private static EsqAccessProfileJpa profile(String id, String loginId, String path, Long changeNo) {
        EsqAccessProfileJpa ret = new EsqAccessProfileJpa();
        ret.setId(id);
        ret.setLoginId(loginId);
        ret.setPath(path);
        ret.setChangeNo(changeNo);
        return ret;
    }

    private static EsqRoleJpa role(String name) {
        EsqRoleJpa ret = new EsqRoleJpa();
        ret.setName(name);
        return ret;
    }

    @Test
    @DisplayName("claimsOf: uid, root path, role names and change number of the login id's access profile")
    void claimsOf_found() {
        when(repository.claims("esq-hauberk@mir0n.pro")).thenReturn(profile("15", "Esq-Hauberk@mir0n.pro", "1.14.", 3L));
        when(repository.claimRoles("15")).thenReturn(List.of(role("SUPERVIZOR"), role("TREE")));

        EsqUserClaims claims = service.claimsOf("esq-hauberk@mir0n.pro");

        assertThat(claims).isEqualTo(new EsqUserClaims("Esq-Hauberk@mir0n.pro", "15", "1.14.",
                List.of("SUPERVIZOR", "TREE"), 3L));
    }

    @Test
    @DisplayName("claimsOf: no change number and no roles -> 0 and an empty list")
    void claimsOf_noChangeNoNoRoles() {
        when(repository.claims("mainadmin")).thenReturn(profile("5", "mainadmin", "1.", null));
        when(repository.claimRoles("5")).thenReturn(List.of());

        EsqUserClaims claims = service.claimsOf("mainadmin");

        assertThat(claims.roles()).isEmpty();
        assertThat(claims.changeNo()).isZero();
    }

    @Test
    @DisplayName("claimsOf: unknown login id -> null, roles never read")
    void claimsOf_notFound() {
        when(repository.claims("nobody")).thenReturn(null);

        assertThat(service.claimsOf("nobody")).isNull();
        verify(repository, never()).claimRoles(any());
    }
}
