package ha.org.hk.memms.service;

import com.querydsl.jpa.impl.JPAQueryFactory;
import ha.org.hk.memms.repository.ItemRepository;
import ha.org.hk.memms.repository.MBMRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class ItemService {

    @Autowired
    private JPAQueryFactory queryFactory;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private MBMRepository mbmRepository;

//    public void findItemByCode(Integer code) {
//
//    }

}
