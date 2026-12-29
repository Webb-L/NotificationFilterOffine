package top.webb_l.notificationfilter.offline.data.export_and_import

import top.webb_l.notificationfilter.offline.model.rules.RuleOutputModel

data class RuleOutputData(
    val titleVariable: String,
    val subtitleVariable: String,
    val contentVariable: String,
) {
    /**
     * RuleOutputData To RuleOutputModel
     * @param rUid String
     * @return RuleOutputModel
     */
    fun toModel(rUid: String): RuleOutputModel =
        RuleOutputModel(
            rUid = rUid,
            titleVariable = titleVariable,
            subtitleVariable = subtitleVariable,
            contentVariable = contentVariable
        )
}
