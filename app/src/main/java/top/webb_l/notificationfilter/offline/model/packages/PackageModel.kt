package top.webb_l.notificationfilter.offline.model.packages

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.MyApplication.Companion.myContext
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.export_and_import.PackageData

/**
 * 存储用户设备上的所有应用
 */
@Entity(
    tableName = "package",
    indices = [Index(value = ["packageName", "uid"], unique = true)]
)
data class PackageModel(
    // ID
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    val id: Int = 0,
    // 应用
    @Expose
    @ColumnInfo(name = "name", typeAffinity = ColumnInfo.TEXT)
    var name: String,
    // 应用包名
    @Expose
    @ColumnInfo(name = "packageName", typeAffinity = ColumnInfo.TEXT)
    var packageName: String,
    // 通知渠道
    @Expose
    @ColumnInfo(name = "channels", typeAffinity = ColumnInfo.TEXT)
    var channels: String,
    // 系统用户id
    @Expose
    @ColumnInfo(name = "uid", typeAffinity = ColumnInfo.INTEGER)
    val uid: Int = 0,
    // 是否可以打开
    @ColumnInfo(name = "isLaunch", typeAffinity = ColumnInfo.INTEGER)
    var isLaunch: Boolean = true,
    // 是否系统应用
    @ColumnInfo(name = "isSystem", typeAffinity = ColumnInfo.INTEGER)
    var isSystem: Boolean = true,
    // 是否永久保存通知
    @ColumnInfo(name = "isSaveNotification", typeAffinity = ColumnInfo.INTEGER)
    var isSaveNotification: Boolean = false,
    // 是否记录通知
    @ColumnInfo(name = "isRecordNotification", typeAffinity = ColumnInfo.INTEGER)
    var isRecordNotification: Boolean = true,
) {
    /**
     * 将PackageModel 转 PackageData。
     * @return PackageData
     */
    fun toPackageData() = PackageData(name, packageName, uid)

    fun toExportPackageData(type: Int) =
        PackageData.ExportPackageData(id, name, packageName, type, uid)

    /**
     * 显示应用名称。
     * @return String
     */
    fun buildName() = name + (if (uid != 0) "(${
        myContext.getString(
            R.string.double_open
        )
    })" else "")

    companion object {
        /**
         * 将PackageModel 转 PackageData。
         * @param packageModel PackageModel
         * @return PackageData
         */
        fun modelToData(packageModel: PackageModel) = PackageData(
            packageModel.name,
            packageModel.packageName,
            packageModel.uid,
        )

        /**
         * 将List<PackageModel> 转 List<PackageData>。
         * @param packageModels List<PackageModel>
         * @return List<PackageData>
         */
        fun toPackageData(packageModels: List<PackageModel>): List<PackageData> =
            mutableListOf<PackageData>().apply {
                for (packageModel in packageModels) {
                    add(modelToData(packageModel))
                }
            }
    }
}

data class PackageSimpleModel(
    val id: Int = 0,
    var name: String,
    var packageName: String,
    val uid: Int = 0,
) {
    fun buildName() = name + (if (uid != 0) "(${
        myContext.getString(
            R.string.double_open
        )
    })" else "")
}