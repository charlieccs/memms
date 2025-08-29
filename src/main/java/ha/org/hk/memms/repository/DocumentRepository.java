package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.Document;

public interface DocumentRepository extends BaseRepository<Document, Integer> {

    int countByMbmId(Integer id);
}
