package com.suiji.controller;

import com.suiji.entity.Record;
import com.suiji.entity.RecordType;
import com.suiji.repository.RecordRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 记录的增删改查。
 */
@RestController
@RequestMapping("/api/records")
@CrossOrigin
public class RecordController {

    private final RecordRepository recordRepository;

    public RecordController(RecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    /** 查询记录，可选按 type 过滤 */
    @GetMapping
    public List<Record> list(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
                             @RequestParam(required = false) RecordType type) {
        if (type != null) {
            return recordRepository.findByUserIdAndTypeOrderByHappenedAtDesc(userId, type);
        }
        return recordRepository.findByUserIdOrderByHappenedAtDesc(userId);
    }

    /** 手动新增一条记录 */
    @PostMapping
    public Record create(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
                         @RequestBody Record record) {
        record.setId(null);
        record.setUserId(userId);
        return recordRepository.save(record);
    }

    /** 修改记录 */
    @PutMapping("/{id}")
    public Record update(@PathVariable Long id, @RequestBody Record record) {
        record.setId(id);
        return recordRepository.save(record);
    }

    /** 删除记录 */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        recordRepository.deleteById(id);
    }
}
