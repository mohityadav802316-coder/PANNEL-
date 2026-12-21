#include "logger.hpp"

#include <android/log.h>
#include <chrono>
#include <sstream>

namespace vgl {

Logger::Logger(size_t maxEntries) : maxEntries_(maxEntries) {}

long long Logger::currentTimeMs() {
    using namespace std::chrono;
    return duration_cast<milliseconds>(system_clock::now().time_since_epoch()).count();
}

const char* Logger::levelToString(LogLevel level) {
    switch (level) {
        case LogLevel::INFO: return "INFO";
        case LogLevel::WARN: return "WARN";
        case LogLevel::DEBUG: return "DEBUG";
        case LogLevel::ERROR: return "ERROR";
    }
    return "INFO";
}

void Logger::log(LogLevel level, const std::string& tag, const std::string& message) {
    const android_LogPriority prio =
        level == LogLevel::ERROR ? ANDROID_LOG_ERROR :
        level == LogLevel::WARN ? ANDROID_LOG_WARN :
        level == LogLevel::DEBUG ? ANDROID_LOG_DEBUG : ANDROID_LOG_INFO;

    __android_log_print(prio, "VGL_NATIVE", "[%s] %s", tag.c_str(), message.c_str());

    std::lock_guard<std::mutex> lock(mutex_);
    if (entries_.size() >= maxEntries_) {
        entries_.erase(entries_.begin());
    }
    entries_.push_back(LogEntry{currentTimeMs(), level, tag, message});
}

void Logger::info(const std::string& tag, const std::string& message) {
    log(LogLevel::INFO, tag, message);
}

void Logger::warn(const std::string& tag, const std::string& message) {
    log(LogLevel::WARN, tag, message);
}

void Logger::debug(const std::string& tag, const std::string& message) {
    log(LogLevel::DEBUG, tag, message);
}

void Logger::error(const std::string& tag, const std::string& message) {
    log(LogLevel::ERROR, tag, message);
}

std::vector<LogEntry> Logger::getEntries() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return entries_;
}

std::string Logger::serializeEntries() const {
    std::lock_guard<std::mutex> lock(mutex_);
    std::ostringstream out;
    for (size_t i = 0; i < entries_.size(); ++i) {
        const auto& e = entries_[i];
        out << e.timestampMs << "|" << levelToString(e.level) << "|" << e.tag << "|" << e.message;
        if (i + 1 < entries_.size()) {
            out << "\n";
        }
    }
    return out.str();
}

void Logger::clear() {
    std::lock_guard<std::mutex> lock(mutex_);
    entries_.clear();
}

} // namespace vgl
