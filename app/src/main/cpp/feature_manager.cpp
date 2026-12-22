#include "feature_manager.hpp"

#include <sstream>

namespace vgl {

FeatureManager::FeatureManager() {
    std::lock_guard<std::mutex> lock(mutex_);
    seedDefaultsLocked();
}

void FeatureManager::seedDefaultsLocked() {
    features_ = {
        {"hud_scanline", "HUD Scanline Overlay", "VISUAL", "Internal terminal scanline shader rendered inside this app only.", true},
        {"matrix_backdrop", "Matrix Grid Backdrop", "VISUAL", "Animated neon-green circuit background rendered in local Canvas.", true},
        {"perm_watcher", "Permission Audit Guard", "SECURITY", "Verifies real Android permission state on resume before toggle.", true},
        {"local_telemetry", "Local Session Telemetry", "ENGINE", "Tracks in-process uptime, toggle attempts, and module status.", true},
        {"diagnostic_log", "Ring-Buffer Logger", "ENGINE", "Captures structured 100% TRUSTED diagnostic logs in memory.", true},
        {"contact_gate", "Full-Screen Contact Gate", "100% TRUSTED", "Launches dedicated ContactActivity when all required permissions pass.", true}
    };
}

bool FeatureManager::setFeatureEnabled(const std::string& id, bool enabled) {
    std::lock_guard<std::mutex> lock(mutex_);
    for (auto& f : features_) {
        if (f.id == id) {
            f.enabled = enabled;
            return true;
        }
    }
    return false;
}

bool FeatureManager::isFeatureEnabled(const std::string& id) const {
    std::lock_guard<std::mutex> lock(mutex_);
    for (const auto& f : features_) {
        if (f.id == id) return f.enabled;
    }
    return false;
}

int FeatureManager::enabledCount() const {
    std::lock_guard<std::mutex> lock(mutex_);
    int count = 0;
    for (const auto& f : features_) {
        if (f.enabled) count++;
    }
    return count;
}

int FeatureManager::totalCount() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return static_cast<int>(features_.size());
}

std::string FeatureManager::serializeFeatures() const {
    std::lock_guard<std::mutex> lock(mutex_);
    std::ostringstream out;
    for (size_t i = 0; i < features_.size(); ++i) {
        const auto& f = features_[i];
        out << f.id << "|" << f.name << "|" << f.category << "|"
            << f.description << "|" << (f.enabled ? "1" : "0");
        if (i + 1 < features_.size()) out << "\n";
    }
    return out.str();
}

void FeatureManager::resetAll() {
    std::lock_guard<std::mutex> lock(mutex_);
    seedDefaultsLocked();
}

} // namespace vgl
