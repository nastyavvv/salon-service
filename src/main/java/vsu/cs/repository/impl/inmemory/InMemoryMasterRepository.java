package vsu.cs.repository.impl.inmemory;

import vsu.cs.domain.Master;
import vsu.cs.repository.MasterRepository;

import java.util.concurrent.atomic.AtomicLong;

public class InMemoryMasterRepository extends InMemoryRepository<Master, Long> implements MasterRepository {
    public InMemoryMasterRepository() {
        super(new AtomicLong(0)::incrementAndGet);
    }
}
