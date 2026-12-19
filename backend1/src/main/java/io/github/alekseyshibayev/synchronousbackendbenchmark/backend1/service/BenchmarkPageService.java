package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.entity.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.enums.Protocol;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.BenchmarkRow;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.HistoryPageResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.HistoryRowResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.repository.BenchmarkRunRepository;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@Service
@RequiredArgsConstructor
public class BenchmarkPageService {

    private static final int PAGE_SIZE = 10;

    private final BenchmarkRunRepository repository;

    public void populateModel(Model model) {
        Slice<BenchmarkRun> rest = slice(Protocol.REST);
        Slice<BenchmarkRun> grpc = slice(Protocol.GRPC);
        model.addAttribute("restHistory", rest.getContent().stream().map(BenchmarkRow::from).toList());
        model.addAttribute("grpcHistory", grpc.getContent().stream().map(BenchmarkRow::from).toList());
        model.addAttribute("restHasNext", rest.hasNext());
        model.addAttribute("grpcHasNext", grpc.hasNext());
        addPageCursor(model, "rest", rest);
        addPageCursor(model, "grpc", grpc);
    }

    public HistoryPageResponse getHistory(String protocol, String cursorCreatedAt, Long cursorId, Integer size) {
        Protocol domainProtocol = Protocol.fromValue(protocol);
        if (size != null && (size < 1 || size > 100)) {
            throw new IllegalArgumentException("Размер страницы должен быть от 1 до 100");
        }
        Cursor parsed = parseCursor(cursorCreatedAt, cursorId);
        int pageSize = size == null ? PAGE_SIZE : size;
        Slice<BenchmarkRun> slice = parsed == null
                ? repository.findByProtocolOrderByCreatedAtDescIdDesc(domainProtocol.name(),
                        PageRequest.of(0, pageSize))
                : repository.findHistoryBefore(domainProtocol.name(), parsed.createdAt(), parsed.id(),
                        PageRequest.of(0, pageSize));
        List<HistoryRowResponse> rows = slice.getContent().stream()
                .map(BenchmarkPageService::toHistoryRow)
                .toList();
        Cursor next = nextCursor(slice);
        return new HistoryPageResponse()
                .rows(rows)
                .hasNext(slice.hasNext())
                .nextCreatedAt(next == null ? null : formatInstant(next.createdAt()))
                .nextId(next == null ? null : next.id());
    }

    private Slice<BenchmarkRun> slice(Protocol protocol) {
        return repository.findByProtocolOrderByCreatedAtDescIdDesc(protocol.name(), PageRequest.of(0, PAGE_SIZE));
    }

    private static void addPageCursor(Model model, String protocol, Slice<BenchmarkRun> slice) {
        Cursor next = nextCursor(slice);
        model.addAttribute(protocol + "NextCreatedAt", next == null ? null : formatInstant(next.createdAt()));
        model.addAttribute(protocol + "NextId", next == null ? null : next.id());
    }

    private static Cursor nextCursor(Slice<BenchmarkRun> slice) {
        if (!slice.hasNext() || slice.getContent().isEmpty()) {
            return null;
        }
        BenchmarkRun last = slice.getContent().get(slice.getContent().size() - 1);
        return new Cursor(last.getCreatedAt(), last.getId());
    }

    private static Cursor parseCursor(String cursorCreatedAt, Long cursorId) {
        boolean hasCreatedAt = cursorCreatedAt != null && !cursorCreatedAt.isBlank();
        if (!hasCreatedAt && cursorId == null) {
            return null;
        }
        if (!hasCreatedAt || cursorId == null) {
            throw new IllegalArgumentException("Некорректный курсор: укажите cursorCreatedAt и cursorId вместе");
        }
        try {
            return new Cursor(Instant.parse(cursorCreatedAt), cursorId);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Некорректный курсор", e);
        }
    }

    private static String formatInstant(Instant instant) {
        return DateTimeFormatter.ISO_INSTANT.format(instant);
    }

    private static HistoryRowResponse toHistoryRow(BenchmarkRun run) {
        BenchmarkRow row = BenchmarkRow.from(run);
        return new HistoryRowResponse()
                .createdAt(row.createdAt())
                .requestCount(row.requestCount())
                .itemCount(row.itemCount())
                .durationMs(row.durationMs())
                .payloadBytes(row.payloadBytes())
                .payloadKb(row.payloadKb());
    }

    private record Cursor(Instant createdAt, Long id) {
    }
}
