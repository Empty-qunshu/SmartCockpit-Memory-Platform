package com.example.service;

import com.example.dto.MemoryEventDTO;
import com.example.model.UserMemoryDO;
import org.springframework.stereotype.Service;

@Service
public class MemoryVersionService {

    public boolean isNewer(MemoryEventDTO event, UserMemoryDO current) {
        return current == null
                || current.getVersion() == null
                || event.getVersion() > current.getVersion();
    }
}
