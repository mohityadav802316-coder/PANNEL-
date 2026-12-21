#include "config_manager.hpp"

#include <sstream>

namespace vgl {

ConfigManager::ConfigManager() {
    std::lock_guard<std::mutex> lock(mutex_);
    applyDefaultsLocked();
}

void ConfigManager::applyDefaultsLocked() {
    values_.clear();
    values_["profile_mode"] = "BALANCED_HUD";
    values_["glow_intensity"] = "0.85";
    values_["scanline_fx"] = "true";
    values_["pulse_speed_ms"] = "1600";
    values_["verbose_logs"] = "true";
    values_["auto_recheck_perms"] = "true";
}

void ConfigManager::setValue(const std::string& key, const std::string& value) {
    std::lock_guard<std::mutex> lock(mutex_);
    values_[key] = value;
}

std::string ConfigManager::getValue(const std::string& key, const std::string& fallback) const {
    std::lock_guard<std::mutex> lock(mutex_);
    auto it = values_.find(key);
    return it != values_.end() ? it->second : fallback;
}

std::string ConfigManager::serializeAll() const {
    std::lock_guard<std::mutex> lock(mutex_);
    std::ostringstream out;
    bool first = true;
    for (const auto& [k, v] : values_) {
        if (!first) out << "\n";
        out << k << "=" << v;
        first = false;
    }
    return out.str();
}

void ConfigManager::resetDefaults() {
    std::lock_guard<std::mutex> lock(mutex_);
    applyDefaultsLocked();
}

} // namespace vgl
