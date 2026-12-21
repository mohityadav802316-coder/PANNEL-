#pragma once

#include <mutex>
#include <string>
#include <vector>

namespace vgl {

struct DemoFeature {
    std::string id;
    std::string name;
    std::string category;
    std::string description;
    bool enabled;
};

/**
 * Manages strictly internal in-app UI/companion demo modules.
 * Never touches, injects into, inspects, or modifies any other app or game.
 */
class FeatureManager {
public:
    FeatureManager();

    bool setFeatureEnabled(const std::string& id, bool enabled);
    bool isFeatureEnabled(const std::string& id) const;
    int enabledCount() const;
    int totalCount() const;
    std::string serializeFeatures() const;
    void resetAll();

private:
    void seedDefaultsLocked();

    mutable std::mutex mutex_;
    std::vector<DemoFeature> features_;
};

} // namespace vgl
