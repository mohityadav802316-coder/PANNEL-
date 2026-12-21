#pragma once

#include <map>
#include <mutex>
#include <string>

namespace vgl {

/**
 * Local in-memory configuration store synchronized with Android SharedPreferences.
 * Contains only safe UI/demo preferences (scanlines, telemetry rate, sound, profile).
 */
class ConfigManager {
public:
    ConfigManager();

    void setValue(const std::string& key, const std::string& value);
    std::string getValue(const std::string& key, const std::string& fallback = "") const;
    std::string serializeAll() const;
    void resetDefaults();

private:
    void applyDefaultsLocked();

    mutable std::mutex mutex_;
    std::map<std::string, std::string> values_;
};

} // namespace vgl
