package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.UserProfile;
import org.springframework.data.jpa.repository.Query;

public interface UserProfileRepository extends BaseRepository<UserProfile, Integer> {

    @Query
    UserProfile findByUserId(String userId);
}
