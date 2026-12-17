package com.syatiku.netaachievements;

public enum Achievement {
   FIRST_LAVA_BATH("first_lava_bath", "最初に溶岩に入浴して死んだ人"),
   FALL_DEATH_100("fall_death_100", "記念すべきサーバー通算100回目の落下死をした人"),
   FIRST_FALL_DEATH("first_fall_death", "最初に落下死した人"),
   FIRST_DROWN("first_drown", "最初に溺れ死んだ人"),
   FIRST_STARVE("first_starve", "最初に飢え死にした人"),
   FIRST_CACTUS("first_cactus", "最初にサボテンに刺さって死んだ人"),
   FIRST_OWN_TNT("first_own_tnt", "最初に自分で着火したTNTで爆死した人"),
   FIRST_CREEPER("first_creeper", "最初にクリーパーに爆殺された人"),
   FIRST_ZOMBIE("first_zombie", "最初にゾンビに殴り殺された人"),
   FIRST_ENDERMAN("first_enderman", "最初にエンダーマンと目を合わせて死んだ人"),
   FIRST_BED_BOOM("first_bed_boom", "最初にネザーでベッド爆発に巻き込まれて死んだ人"),
   FIRST_ANVIL("first_anvil", "最初に金床に潰されて死んだ人"),
   FIRST_LIGHTNING("first_lightning", "最初に雷に打たれた人"),
   FIRST_ELYTRA_CRASH("first_elytra_crash", "最初にエリトラで壁に激突死した人"),
   FIRST_KILL_OWN_PET("first_kill_own_pet", "最初に自分のペットを手にかけた人"),
   FIRST_VILLAGER_PUNCH("first_villager_punch", "最初に村人を殴った人"),
   DEATH_100("death_100", "記念すべきサーバー通算100回目の死亡をした人"),
   FIRST_MIDNIGHT_LOGIN("first_midnight_login", "最初にリアル深夜3時台にログインした人"),
   FIRST_BOAT_LAND("first_boat_land", "最初にボートで陸をガリガリ走った人"),
   FIRST_VOID("first_void", "最初に奈落に落ちた人");

   private final String id;
   private final String defaultName;

   Achievement(String nullxx, String nullxxx) {
      this.id = nullxx;
      this.defaultName = nullxxx;
   }

   public String getId() {
      return this.id;
   }

   public String getDefaultName() {
      return this.defaultName;
   }

   public static Achievement byId(String var0) {
      for (Achievement var4 : values()) {
         if (var4.id.equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return null;
   }
}
