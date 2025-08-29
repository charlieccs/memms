package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.Item;
import org.springframework.data.jpa.repository.Query;


public interface ItemRepository extends BaseRepository<Item, Integer> {

    @Query
    Item findByDescription(String description);
}
