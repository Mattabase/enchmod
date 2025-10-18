package team.lodestar.enchmod.common.data.attachment;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractProjectileData {
    protected List<ProjectileDataType> dataTypes = new ArrayList<>();

    public boolean isDirty;

    public AbstractProjectileData() {
    }

    public AbstractProjectileData(List<ProjectileDataType> dataTypes) {
        this.dataTypes = dataTypes;
        syncDataTypes(dataTypes);
    }

    protected void syncDataTypes(List<ProjectileDataType> inbound) {
        for (ProjectileDataType type : dataTypes) {
            for (ProjectileDataType inboundType : inbound) {
                if (type.getType().equals(inboundType.getType())) {
                    type.setValue(inboundType.getValue());
                }
            }
        }
    }

    protected ProjectileDataType addDataType(String name, float defaultValue) {
        for (ProjectileDataType dataType : dataTypes) {
            if (dataType.getType().equals(name)) {
                return dataType;
            }
        }
        var data = new ProjectileDataType(name, defaultValue);
        dataTypes.add(data);
        return data;
    }

    protected void markDirty() {
        isDirty = true;
    }
}