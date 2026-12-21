#pragma once

#include <mutex>
#include <string>
#include <vector>

namespace vgl {

enum class LogLevel {
    INFO,
    WARN,
    DEBUG,
    ERROR
};

struct LogEntry {
    long long timestampMs;
    LogLevel level;
    std::string tag;
    std::string message;
};

/**
 * In-process ring-buffered terminal logger for the VGL PHYCHO PANNEL demo engine.
 * Operates strictly within this application process.
 */
class Logger {
public:
    explicit Logger(size_t maxEntries = 200);

    void log(LogLevel level, const std::string& tag, const std::string& message);
    void info(const std::string& tag, const std::string& message);
    void warn(const std::string& tag, const std::string& message);
    void debug(const std::string& tag, const std::string& message);
    void error(const std::string& tag, const std::string& message);

    std::vector<LogEntry> getEntries() const;
    std::string serializeEntries() const;
    void clear();

private:
    static long long currentTimeMs();
    static const char* levelToString(LogLevel level);

    size_t maxEntries_;
    mutable std::mutex mutex_;
    std::vector<LogEntry> entries_;
};

} // namespace vgl
