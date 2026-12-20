#![allow(non_camel_case_types, non_snake_case)]

use std::ffi::c_void;

pub type jboolean = u8;
pub type jint = i32;
pub type jlong = i64;
pub type jfloat = f32;

const FLY_ENABLED: jint = 1;
const SPEED_ENABLED: jint = 2;
const FULLBRIGHT_ENABLED: jint = 4;
const FLY_SNAPSHOT: jint = 8;
const SPEED_SNAPSHOT: jint = 16;
const REAPPLY_FLY: jint = 32;
const REAPPLY_SPEED: jint = 64;
const REAPPLY_FULLBRIGHT: jint = 128;
const NOCLIP_ENABLED: jint = 256;
const XRAY_ENABLED: jint = 512;
const NOCLIP_SNAPSHOT: jint = 1024;
const REAPPLY_NOCLIP: jint = 2048;
const AUTO_CLICK_ENABLED: jint = 4096;
const AUTO_CLICK_ACTION: jint = 8192;
const REACH_ENABLED: jint = 16384;
const REACH_SNAPSHOT: jint = 32768;
const REAPPLY_REACH: jint = 65536;
const NO_FALL_ENABLED: jint = 131072;
const NO_FALL_SNAPSHOT: jint = 262144;
const REAPPLY_NO_FALL: jint = 524288;
const FAST_BREAK_ENABLED: jint = 1048576;
const FAST_BREAK_SNAPSHOT: jint = 2097152;
const REAPPLY_FAST_BREAK: jint = 4194304;
const AUTO_SPRINT_ENABLED: jint = 8388608;
const HIGH_JUMP_ENABLED: jint = 16777216;
const HIGH_JUMP_SNAPSHOT: jint = 33554432;
const REAPPLY_HIGH_JUMP: jint = 67108864;
const STEP_ENABLED: jint = 134217728;
const STEP_SNAPSHOT: jint = 268435456;
const REAPPLY_STEP: jint = 536870912;
const FAKE_LAG_ENABLED: jlong = 1_i64 << 32;
const ENTITY_ESP_ENABLED: jlong = 2_i64 << 32;
const BLOCK_ESP_ENABLED: jlong = 4_i64 << 32;
const AUTO_CRIT_ENABLED: jlong = 8_i64 << 32;
const AUTO_BREACH_SWAP_ENABLED: jlong = 16_i64 << 32;
const AUTO_MACE_ENABLED: jlong = 32_i64 << 32;
const AUTO_EAT_ENABLED: jlong = 64_i64 << 32;
const AUTO_TOTEM_ENABLED: jlong = 128_i64 << 32;
const INV_MOVE_ENABLED: jlong = 256_i64 << 32;
const HITBOX_SIZE_ENABLED: jlong = 512_i64 << 32;
const AUTO_ATTACK_ENABLED: jlong = 1024_i64 << 32;
const AUTO_CRAFT_ENABLED: jlong = 2048_i64 << 32;
const AUTO_STUN_SLAM_ENABLED: jlong = 4096_i64 << 32;
const AIM_ASSIST_ENABLED: jlong = 8192_i64 << 32;
const ANTI_HUNGER_ENABLED: jlong = 16384_i64 << 32;
const NO_FOG_ENABLED: jlong = 32768_i64 << 32;
const AUTO_RESPAWN_ENABLED: jlong = 65536_i64 << 32;
const ANTI_AFK_ENABLED: jlong = 131072_i64 << 32;
const AUTO_GAP_ENABLED: jlong = 262144_i64 << 32;
const FREECAM_ENABLED: jlong = 524288_i64 << 32;
const SPEED_LEVELS: [jfloat; 4] = [1.5, 2.5, 5.0, 10.0];
const DEFAULT_SPEED_LEVEL_INDEX: usize = 1;
const NIGHT_VISION_DURATION: jint = 240;
const REAPPLY_INTERVAL: jint = 5;

#[derive(Clone, Copy, Debug, PartialEq)]
struct FlySnapshot {
    mayfly: bool,
    flying: bool,
}

#[derive(Clone, Copy, Debug, PartialEq)]
struct NoclipSnapshot {
    no_physics: bool,
    mayfly: bool,
    flying: bool,
}

#[derive(Clone, Copy, Debug, PartialEq)]
struct ReachSnapshot {
    block_range: jfloat,
    entity_range: jfloat,
}

#[derive(Clone, Copy, Debug, PartialEq)]
struct SpeedSnapshot {
    movement_speed: jfloat,
    flying_speed: jfloat,
}

struct CheatState {
    fly_enabled: bool,
    speed_enabled: bool,
    fullbright_enabled: bool,
    noclip_enabled: bool,
    xray_enabled: bool,
    auto_click_enabled: bool,
    reach_enabled: bool,
    no_fall_enabled: bool,
    fast_break_enabled: bool,
    auto_sprint_enabled: bool,
    high_jump_enabled: bool,
    step_enabled: bool,
    fake_lag_enabled: bool,
    entity_esp_enabled: bool,
    block_esp_enabled: bool,
    auto_crit_enabled: bool,
    auto_breach_swap_enabled: bool,
    auto_mace_enabled: bool,
    auto_eat_enabled: bool,
    auto_totem_enabled: bool,
    inv_move_enabled: bool,
    hitbox_size_enabled: bool,
    auto_attack_enabled: bool,
    auto_craft_enabled: bool,
    auto_stun_slam_enabled: bool,
    aim_assist_enabled: bool,
    anti_hunger_enabled: bool,
    no_fog_enabled: bool,
    auto_respawn_enabled: bool,
    anti_afk_enabled: bool,
    auto_gap_enabled: bool,
    freecam_enabled: bool,
    fly_snapshot: Option<FlySnapshot>,
    noclip_snapshot: Option<NoclipSnapshot>,
    reach_snapshot: Option<ReachSnapshot>,
    no_fall_snapshot: Option<jfloat>,
    fast_break_snapshot: Option<jfloat>,
    high_jump_snapshot: Option<jfloat>,
    step_snapshot: Option<jfloat>,
    speed_snapshot: Option<SpeedSnapshot>,
    speed_level_index: usize,
    auto_click_cps: jint,
    auto_click_progress: jint,
    ticks_until_reapply: jint,
}

impl CheatState {
    fn new() -> Self {
        Self {
            fly_enabled: false,
            speed_enabled: false,
            fullbright_enabled: false,
            noclip_enabled: false,
            xray_enabled: false,
            auto_click_enabled: false,
            reach_enabled: false,
            no_fall_enabled: false,
            fast_break_enabled: false,
            auto_sprint_enabled: false,
            high_jump_enabled: false,
            step_enabled: false,
            fake_lag_enabled: false,
            entity_esp_enabled: false,
            block_esp_enabled: false,
            auto_crit_enabled: false,
            auto_breach_swap_enabled: false,
            auto_mace_enabled: false,
            auto_eat_enabled: false,
            auto_totem_enabled: false,
            inv_move_enabled: false,
            hitbox_size_enabled: false,
            auto_attack_enabled: false,
            auto_craft_enabled: false,
            auto_stun_slam_enabled: false,
            aim_assist_enabled: false,
            anti_hunger_enabled: false,
            no_fog_enabled: false,
            auto_respawn_enabled: false,
            anti_afk_enabled: false,
            auto_gap_enabled: false,
            freecam_enabled: false,
            fly_snapshot: None,
            noclip_snapshot: None,
            reach_snapshot: None,
            no_fall_snapshot: None,
            fast_break_snapshot: None,
            high_jump_snapshot: None,
            step_snapshot: None,
            speed_snapshot: None,
            speed_level_index: DEFAULT_SPEED_LEVEL_INDEX,
            auto_click_cps: 8,
            auto_click_progress: 0,
            ticks_until_reapply: 0,
        }
    }

    fn flag_bits(&self) -> jint {
        let mut flags = 0;
        if self.fly_enabled {
            flags |= FLY_ENABLED;
        }
        if self.speed_enabled {
            flags |= SPEED_ENABLED;
        }
        if self.fullbright_enabled {
            flags |= FULLBRIGHT_ENABLED;
        }
        if self.noclip_enabled {
            flags |= NOCLIP_ENABLED;
        }
        if self.xray_enabled {
            flags |= XRAY_ENABLED;
        }
        if self.auto_click_enabled {
            flags |= AUTO_CLICK_ENABLED;
        }
        if self.reach_enabled {
            flags |= REACH_ENABLED;
        }
        if self.no_fall_enabled {
            flags |= NO_FALL_ENABLED;
        }
        if self.fast_break_enabled {
            flags |= FAST_BREAK_ENABLED;
        }
        if self.auto_sprint_enabled {
            flags |= AUTO_SPRINT_ENABLED;
        }
        if self.high_jump_enabled {
            flags |= HIGH_JUMP_ENABLED;
        }
        if self.step_enabled {
            flags |= STEP_ENABLED;
        }
        if self.fly_snapshot.is_some() {
            flags |= FLY_SNAPSHOT;
        }
        if self.speed_snapshot.is_some() {
            flags |= SPEED_SNAPSHOT;
        }
        if self.noclip_snapshot.is_some() {
            flags |= NOCLIP_SNAPSHOT;
        }
        if self.reach_snapshot.is_some() {
            flags |= REACH_SNAPSHOT;
        }
        if self.no_fall_snapshot.is_some() {
            flags |= NO_FALL_SNAPSHOT;
        }
        if self.fast_break_snapshot.is_some() {
            flags |= FAST_BREAK_SNAPSHOT;
        }
        if self.high_jump_snapshot.is_some() {
            flags |= HIGH_JUMP_SNAPSHOT;
        }
        if self.step_snapshot.is_some() {
            flags |= STEP_SNAPSHOT;
        }
        flags
    }

    fn extended_flag_bits(&self) -> jlong {
        let mut flags = 0;
        if self.fake_lag_enabled {
            flags |= FAKE_LAG_ENABLED;
        }
        if self.entity_esp_enabled {
            flags |= ENTITY_ESP_ENABLED;
        }
        if self.block_esp_enabled {
            flags |= BLOCK_ESP_ENABLED;
        }
        if self.auto_crit_enabled {
            flags |= AUTO_CRIT_ENABLED;
        }
        if self.auto_breach_swap_enabled {
            flags |= AUTO_BREACH_SWAP_ENABLED;
        }
        if self.auto_mace_enabled {
            flags |= AUTO_MACE_ENABLED;
        }
        if self.auto_eat_enabled {
            flags |= AUTO_EAT_ENABLED;
        }
        if self.auto_totem_enabled {
            flags |= AUTO_TOTEM_ENABLED;
        }
        if self.inv_move_enabled {
            flags |= INV_MOVE_ENABLED;
        }
        if self.hitbox_size_enabled {
            flags |= HITBOX_SIZE_ENABLED;
        }
        if self.auto_attack_enabled {
            flags |= AUTO_ATTACK_ENABLED;
        }
        if self.auto_craft_enabled {
            flags |= AUTO_CRAFT_ENABLED;
        }
        if self.auto_stun_slam_enabled {
            flags |= AUTO_STUN_SLAM_ENABLED;
        }
        if self.aim_assist_enabled {
            flags |= AIM_ASSIST_ENABLED;
        }
        if self.anti_hunger_enabled {
            flags |= ANTI_HUNGER_ENABLED;
        }
        if self.no_fog_enabled {
            flags |= NO_FOG_ENABLED;
        }
        if self.auto_respawn_enabled {
            flags |= AUTO_RESPAWN_ENABLED;
        }
        if self.anti_afk_enabled {
            flags |= ANTI_AFK_ENABLED;
        }
        if self.auto_gap_enabled {
            flags |= AUTO_GAP_ENABLED;
        }
        if self.freecam_enabled {
            flags |= FREECAM_ENABLED;
        }
        flags
    }

    fn any_enabled(&self) -> bool {
        self.fly_enabled
            || self.speed_enabled
            || self.fullbright_enabled
            || self.noclip_enabled
            || self.xray_enabled
            || self.auto_click_enabled
            || self.reach_enabled
            || self.no_fall_enabled
            || self.fast_break_enabled
            || self.auto_sprint_enabled
            || self.high_jump_enabled
            || self.step_enabled
            || self.fake_lag_enabled
            || self.entity_esp_enabled
            || self.block_esp_enabled
            || self.auto_crit_enabled
            || self.auto_breach_swap_enabled
            || self.auto_mace_enabled
            || self.auto_eat_enabled
            || self.auto_totem_enabled
            || self.inv_move_enabled
            || self.hitbox_size_enabled
            || self.auto_attack_enabled
            || self.auto_craft_enabled
            || self.auto_stun_slam_enabled
            || self.aim_assist_enabled
            || self.anti_hunger_enabled
            || self.no_fog_enabled
            || self.auto_respawn_enabled
            || self.anti_afk_enabled
            || self.auto_gap_enabled
            || self.freecam_enabled
    }

    fn speed_multiplier(&self) -> jfloat {
        SPEED_LEVELS[self.speed_level_index]
    }

    fn set_speed_level(&mut self, index: jint) -> jint {
        let index = index.clamp(0, SPEED_LEVELS.len() as jint - 1) as usize;
        if self.speed_level_index != index {
            self.speed_level_index = index;
            self.ticks_until_reapply = REAPPLY_INTERVAL;
        }
        self.speed_level_index as jint
    }

    fn toggle_fly(&mut self, mayfly: bool, flying: bool) -> bool {
        self.fly_enabled = !self.fly_enabled;
        self.fly_snapshot = if self.fly_enabled {
            Some(FlySnapshot { mayfly, flying })
        } else {
            None
        };
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.fly_enabled
    }

    fn toggle_speed(&mut self, movement_speed: jfloat, flying_speed: jfloat) -> bool {
        self.speed_enabled = !self.speed_enabled;
        self.speed_snapshot = if self.speed_enabled {
            Some(SpeedSnapshot {
                movement_speed,
                flying_speed,
            })
        } else {
            None
        };
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.speed_enabled
    }

    fn toggle_fullbright(&mut self) -> bool {
        self.fullbright_enabled = !self.fullbright_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.fullbright_enabled
    }

    fn toggle_noclip(&mut self, no_physics: bool, mayfly: bool, flying: bool) -> bool {
        self.noclip_enabled = !self.noclip_enabled;
        self.noclip_snapshot = if self.noclip_enabled {
            Some(NoclipSnapshot {
                no_physics,
                mayfly,
                flying,
            })
        } else {
            None
        };
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.noclip_enabled
    }

    fn toggle_xray(&mut self) -> bool {
        self.xray_enabled = !self.xray_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.xray_enabled
    }

    fn toggle_auto_click(&mut self) -> bool {
        self.auto_click_enabled = !self.auto_click_enabled;
        self.auto_click_progress = 0;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_click_enabled
    }

    fn set_auto_click_cps(&mut self, cps: jint) -> jint {
        let cps = cps.clamp(1, 20);
        if self.auto_click_cps != cps {
            self.auto_click_cps = cps;
            self.auto_click_progress = 0;
            self.ticks_until_reapply = REAPPLY_INTERVAL;
        }
        self.auto_click_cps
    }

    fn toggle_reach(&mut self, block_range: jfloat, entity_range: jfloat) -> bool {
        self.reach_enabled = !self.reach_enabled;
        self.reach_snapshot = if self.reach_enabled {
            Some(ReachSnapshot {
                block_range,
                entity_range,
            })
        } else {
            None
        };
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.reach_enabled
    }

    fn toggle_no_fall(&mut self, fall_damage_multiplier: jfloat) -> bool {
        self.no_fall_enabled = !self.no_fall_enabled;
        self.no_fall_snapshot = if self.no_fall_enabled {
            Some(fall_damage_multiplier)
        } else {
            None
        };
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.no_fall_enabled
    }

    fn toggle_fast_break(&mut self, block_break_speed: jfloat) -> bool {
        self.fast_break_enabled = !self.fast_break_enabled;
        self.fast_break_snapshot = if self.fast_break_enabled {
            Some(block_break_speed)
        } else {
            None
        };
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.fast_break_enabled
    }

    fn toggle_auto_sprint(&mut self) -> bool {
        self.auto_sprint_enabled = !self.auto_sprint_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_sprint_enabled
    }

    fn toggle_high_jump(&mut self, jump_strength: jfloat) -> bool {
        self.high_jump_enabled = !self.high_jump_enabled;
        self.high_jump_snapshot = if self.high_jump_enabled {
            Some(jump_strength)
        } else {
            None
        };
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.high_jump_enabled
    }

    fn toggle_step(&mut self, step_height: jfloat) -> bool {
        self.step_enabled = !self.step_enabled;
        self.step_snapshot = if self.step_enabled {
            Some(step_height)
        } else {
            None
        };
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.step_enabled
    }

    fn toggle_fake_lag(&mut self) -> bool {
        self.fake_lag_enabled = !self.fake_lag_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.fake_lag_enabled
    }

    fn toggle_entity_esp(&mut self) -> bool {
        self.entity_esp_enabled = !self.entity_esp_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.entity_esp_enabled
    }

    fn toggle_block_esp(&mut self) -> bool {
        self.block_esp_enabled = !self.block_esp_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.block_esp_enabled
    }

    fn toggle_auto_crit(&mut self) -> bool {
        self.auto_crit_enabled = !self.auto_crit_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_crit_enabled
    }

    fn toggle_auto_breach_swap(&mut self) -> bool {
        self.auto_breach_swap_enabled = !self.auto_breach_swap_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_breach_swap_enabled
    }

    fn toggle_auto_mace(&mut self) -> bool {
        self.auto_mace_enabled = !self.auto_mace_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_mace_enabled
    }

    fn toggle_auto_eat(&mut self) -> bool {
        self.auto_eat_enabled = !self.auto_eat_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_eat_enabled
    }

    fn toggle_auto_totem(&mut self) -> bool {
        self.auto_totem_enabled = !self.auto_totem_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_totem_enabled
    }

    fn toggle_inv_move(&mut self) -> bool {
        self.inv_move_enabled = !self.inv_move_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.inv_move_enabled
    }

    fn toggle_hitbox_size(&mut self) -> bool {
        self.hitbox_size_enabled = !self.hitbox_size_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.hitbox_size_enabled
    }

    fn toggle_auto_attack(&mut self) -> bool {
        self.auto_attack_enabled = !self.auto_attack_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_attack_enabled
    }

    fn toggle_auto_craft(&mut self) -> bool {
        self.auto_craft_enabled = !self.auto_craft_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_craft_enabled
    }

    fn toggle_auto_stun_slam(&mut self) -> bool {
        self.auto_stun_slam_enabled = !self.auto_stun_slam_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_stun_slam_enabled
    }

    fn toggle_aim_assist(&mut self) -> bool {
        self.aim_assist_enabled = !self.aim_assist_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.aim_assist_enabled
    }

    fn toggle_anti_hunger(&mut self) -> bool {
        self.anti_hunger_enabled = !self.anti_hunger_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.anti_hunger_enabled
    }

    fn toggle_no_fog(&mut self) -> bool {
        self.no_fog_enabled = !self.no_fog_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.no_fog_enabled
    }

    fn toggle_auto_respawn(&mut self) -> bool {
        self.auto_respawn_enabled = !self.auto_respawn_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_respawn_enabled
    }

    fn toggle_anti_afk(&mut self) -> bool {
        self.anti_afk_enabled = !self.anti_afk_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.anti_afk_enabled
    }

    fn toggle_auto_gap(&mut self) -> bool {
        self.auto_gap_enabled = !self.auto_gap_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.auto_gap_enabled
    }

    fn toggle_freecam(&mut self) -> bool {
        self.freecam_enabled = !self.freecam_enabled;
        self.ticks_until_reapply = REAPPLY_INTERVAL;
        self.freecam_enabled
    }

    #[cfg(test)]
    fn tick(
        &mut self,
        no_physics: bool,
        mayfly: bool,
        movement_speed: jfloat,
        flying_speed: jfloat,
        night_vision_duration: jint,
    ) -> jint {
        self.tick_with_auto_click(
            no_physics,
            mayfly,
            movement_speed,
            flying_speed,
            night_vision_duration,
            true,
        )
    }

    fn tick_with_auto_click(
        &mut self,
        no_physics: bool,
        mayfly: bool,
        movement_speed: jfloat,
        flying_speed: jfloat,
        night_vision_duration: jint,
        auto_click_allowed: bool,
    ) -> jint {
        let mut actions = 0;
        if self.auto_click_enabled && auto_click_allowed {
            self.auto_click_progress += self.auto_click_cps;
            if self.auto_click_progress >= 20 {
                self.auto_click_progress -= 20;
                actions |= AUTO_CLICK_ACTION;
            }
        }
        if !self.any_enabled() {
            self.ticks_until_reapply = 0;
            return actions;
        }
        self.ticks_until_reapply -= 1;
        if self.ticks_until_reapply > 0 {
            return actions;
        }
        self.ticks_until_reapply = REAPPLY_INTERVAL;

        if self.high_jump_enabled {
            actions |= REAPPLY_HIGH_JUMP;
        }
        if self.step_enabled {
            actions |= REAPPLY_STEP;
        }
        if self.no_fall_enabled {
            actions |= REAPPLY_NO_FALL;
        }
        if self.fast_break_enabled {
            actions |= REAPPLY_FAST_BREAK;
        }
        if self.reach_enabled {
            actions |= REAPPLY_REACH;
        }
        if self.noclip_enabled && (!no_physics || !mayfly) {
            actions |= REAPPLY_NOCLIP;
        }
        if self.fly_enabled && !mayfly {
            actions |= REAPPLY_FLY;
        }
        if self.speed_enabled {
            let speed_multiplier = self.speed_multiplier();
            if let Some(snapshot) = self.speed_snapshot {
                let expected_movement = snapshot.movement_speed * speed_multiplier;
                let expected_flying = snapshot.flying_speed * speed_multiplier;
                if movement_speed.to_bits() != expected_movement.to_bits()
                    || flying_speed.to_bits() != expected_flying.to_bits()
                {
                    actions |= REAPPLY_SPEED;
                }
            }
        }
        if self.fullbright_enabled && night_vision_duration <= REAPPLY_INTERVAL * 2 {
            actions |= REAPPLY_FULLBRIGHT;
        }
        actions
    }

    fn reset(&mut self) {
        let speed_level_index = self.speed_level_index;
        let auto_click_cps = self.auto_click_cps;
        *self = Self::new();
        self.speed_level_index = speed_level_index;
        self.auto_click_cps = auto_click_cps;
    }
}

unsafe fn state_from_handle<'a>(handle: jlong) -> Option<&'a mut CheatState> {
    if handle == 0 {
        None
    } else {
        unsafe { (handle as *mut CheatState).as_mut() }
    }
}

fn pack_speed_snapshot(snapshot: SpeedSnapshot) -> jlong {
    let movement = snapshot.movement_speed.to_bits() as u64;
    let flying = snapshot.flying_speed.to_bits() as u64;
    ((movement << 32) | flying) as jlong
}

fn pack_reach_snapshot(snapshot: ReachSnapshot) -> jlong {
    let block = snapshot.block_range.to_bits() as u64;
    let entity = snapshot.entity_range.to_bits() as u64;
    ((block << 32) | entity) as jlong
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeCreate(
    _env: *mut c_void,
    _class: *mut c_void,
) -> jlong {
    Box::into_raw(Box::new(CheatState::new())) as jlong
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeDestroy(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) {
    if handle != 0 {
        unsafe { drop(Box::from_raw(handle as *mut CheatState)) };
    }
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeFlags(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jint {
    unsafe { state_from_handle(handle) }
        .map(|state| state.flag_bits())
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeExtendedFlags(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jlong {
    unsafe { state_from_handle(handle) }
        .map(|state| state.extended_flag_bits())
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleFly(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    mayfly: jboolean,
    flying: jboolean,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_fly(mayfly != 0, flying != 0) as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleSpeed(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    movement_speed: jfloat,
    flying_speed: jfloat,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_speed(movement_speed, flying_speed) as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleFullbright(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_fullbright() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleNoclip(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    no_physics: jboolean,
    mayfly: jboolean,
    flying: jboolean,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_noclip(no_physics != 0, mayfly != 0, flying != 0) as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleXray(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_xray() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoClick(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_click() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeSetAutoClickCps(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    cps: jint,
) -> jint {
    unsafe { state_from_handle(handle) }
        .map(|state| state.set_auto_click_cps(cps))
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleReach(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    block_range: jfloat,
    entity_range: jfloat,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_reach(block_range, entity_range) as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeReachSnapshot(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jlong {
    unsafe { state_from_handle(handle) }
        .and_then(|state| state.reach_snapshot)
        .map(pack_reach_snapshot)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleNoFall(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    fall_damage_multiplier: jfloat,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_no_fall(fall_damage_multiplier) as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeNoFallSnapshot(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jfloat {
    unsafe { state_from_handle(handle) }
        .and_then(|state| state.no_fall_snapshot)
        .unwrap_or(0.0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleFastBreak(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    block_break_speed: jfloat,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_fast_break(block_break_speed) as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeFastBreakSnapshot(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jfloat {
    unsafe { state_from_handle(handle) }
        .and_then(|state| state.fast_break_snapshot)
        .unwrap_or(0.0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoSprint(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_sprint() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleHighJump(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    jump_strength: jfloat,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_high_jump(jump_strength) as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeHighJumpSnapshot(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jfloat {
    unsafe { state_from_handle(handle) }
        .and_then(|state| state.high_jump_snapshot)
        .unwrap_or(0.0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleStep(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    step_height: jfloat,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_step(step_height) as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeStepSnapshot(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jfloat {
    unsafe { state_from_handle(handle) }
        .and_then(|state| state.step_snapshot)
        .unwrap_or(0.0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleFakeLag(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_fake_lag() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleEntityEsp(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_entity_esp() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleBlockEsp(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_block_esp() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoCrit(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_crit() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoBreachSwap(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_breach_swap() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoMace(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_mace() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoEat(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_eat() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoTotem(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_totem() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleInvMove(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_inv_move() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleHitboxSize(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_hitbox_size() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoAttack(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_attack() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoCraft(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_craft() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoStunSlam(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_stun_slam() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAimAssist(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_aim_assist() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAntiHunger(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_anti_hunger() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleNoFog(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_no_fog() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoRespawn(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_respawn() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAntiAfk(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_anti_afk() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleAutoGap(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_auto_gap() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeToggleFreecam(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jboolean {
    unsafe { state_from_handle(handle) }
        .map(|state| state.toggle_freecam() as jboolean)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeNoclipSnapshot(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jint {
    unsafe { state_from_handle(handle) }
        .and_then(|state| state.noclip_snapshot)
        .map(|snapshot| {
            (snapshot.no_physics as jint)
                | ((snapshot.mayfly as jint) << 1)
                | ((snapshot.flying as jint) << 2)
        })
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeFlySnapshot(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jint {
    unsafe { state_from_handle(handle) }
        .and_then(|state| state.fly_snapshot)
        .map(|snapshot| (snapshot.mayfly as jint) | ((snapshot.flying as jint) << 1))
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeSpeedSnapshot(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jlong {
    unsafe { state_from_handle(handle) }
        .and_then(|state| state.speed_snapshot)
        .map(pack_speed_snapshot)
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeTick(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    no_physics: jboolean,
    mayfly: jboolean,
    movement_speed: jfloat,
    flying_speed: jfloat,
    night_vision_duration: jint,
    auto_click_allowed: jboolean,
) -> jint {
    unsafe { state_from_handle(handle) }
        .map(|state| {
            state.tick_with_auto_click(
                no_physics != 0,
                mayfly != 0,
                movement_speed,
                flying_speed,
                night_vision_duration,
                auto_click_allowed != 0,
            )
        })
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeReset(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) {
    if let Some(state) = unsafe { state_from_handle(handle) } {
        state.reset();
    }
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeSpeedMultiplier(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
) -> jfloat {
    unsafe { state_from_handle(handle) }
        .map(|state| state.speed_multiplier())
        .unwrap_or(SPEED_LEVELS[DEFAULT_SPEED_LEVEL_INDEX])
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeSetSpeedLevel(
    _env: *mut c_void,
    _class: *mut c_void,
    handle: jlong,
    index: jint,
) -> jint {
    unsafe { state_from_handle(handle) }
        .map(|state| state.set_speed_level(index))
        .unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeSpeedLevelCount(
    _env: *mut c_void,
    _class: *mut c_void,
) -> jint {
    SPEED_LEVELS.len() as jint
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeReapplyInterval(
    _env: *mut c_void,
    _class: *mut c_void,
) -> jint {
    REAPPLY_INTERVAL
}

#[no_mangle]
pub extern "system" fn Java_de_noahtheis13_shaderzen_client_rust_NativeCheatState_nativeNightVisionDuration(
    _env: *mut c_void,
    _class: *mut c_void,
) -> jint {
    NIGHT_VISION_DURATION
}

#[cfg(test)]
mod tests {
    use super::*;

    type ToggleFn = fn(&mut CheatState) -> bool;

    #[test]
    fn fly_toggle_stores_and_clears_snapshot() {
        let mut state = CheatState::new();
        assert!(state.toggle_fly(false, false));
        assert_eq!(
            state.fly_snapshot,
            Some(FlySnapshot {
                mayfly: false,
                flying: false
            })
        );
        assert_ne!(state.flag_bits() & FLY_SNAPSHOT, 0);
        assert!(!state.toggle_fly(true, true));
        assert_eq!(state.fly_snapshot, None);
        assert_eq!(state.flag_bits() & (FLY_ENABLED | FLY_SNAPSHOT), 0);
    }

    #[test]
    fn speed_toggle_stores_and_clears_snapshot() {
        let mut state = CheatState::new();
        assert!(state.toggle_speed(0.1, 0.05));
        assert_eq!(
            state.speed_snapshot,
            Some(SpeedSnapshot {
                movement_speed: 0.1,
                flying_speed: 0.05
            })
        );
        assert!(!state.toggle_speed(0.25, 0.125));
        assert_eq!(state.speed_snapshot, None);
        assert_eq!(state.flag_bits() & (SPEED_ENABLED | SPEED_SNAPSHOT), 0);
    }

    #[test]
    fn speed_reapply_checks_movement_and_flying_values() {
        let mut state = CheatState::new();
        state.toggle_speed(0.1, 0.05);
        state.ticks_until_reapply = 1;
        assert_eq!(state.tick(false, true, 0.25, 0.125, -1) & REAPPLY_SPEED, 0);
        state.ticks_until_reapply = 1;
        assert_ne!(state.tick(false, true, 0.1, 0.125, -1) & REAPPLY_SPEED, 0);
        state.ticks_until_reapply = 1;
        assert_ne!(state.tick(false, true, 0.25, 0.05, -1) & REAPPLY_SPEED, 0);
    }

    #[test]
    fn tick_waits_for_reapply_interval() {
        let mut state = CheatState::new();
        state.toggle_fullbright();
        assert_eq!(state.tick(false, true, 0.1, 0.05, -1), 0);
        assert_eq!(state.ticks_until_reapply, REAPPLY_INTERVAL - 1);
    }

    #[test]
    fn tick_reports_all_required_reapplies() {
        let mut state = CheatState::new();
        state.toggle_fly(false, false);
        state.toggle_speed(0.1, 0.05);
        state.toggle_fullbright();
        state.ticks_until_reapply = 1;
        let actions = state.tick(false, false, 0.1, 0.05, REAPPLY_INTERVAL * 2);
        assert_eq!(
            actions & (REAPPLY_FLY | REAPPLY_SPEED | REAPPLY_FULLBRIGHT),
            REAPPLY_FLY | REAPPLY_SPEED | REAPPLY_FULLBRIGHT
        );
        assert_eq!(state.ticks_until_reapply, REAPPLY_INTERVAL);
    }

    #[test]
    fn noclip_toggle_stores_and_clears_snapshot() {
        let mut state = CheatState::new();
        assert!(state.toggle_noclip(false, false, false));
        assert_eq!(
            state.noclip_snapshot,
            Some(NoclipSnapshot {
                no_physics: false,
                mayfly: false,
                flying: false
            })
        );
        assert_ne!(state.flag_bits() & NOCLIP_SNAPSHOT, 0);
        assert!(!state.toggle_noclip(true, true, true));
        assert_eq!(state.noclip_snapshot, None);
        assert_eq!(state.flag_bits() & (NOCLIP_ENABLED | NOCLIP_SNAPSHOT), 0);
    }

    #[test]
    fn xray_toggle_updates_flags() {
        let mut state = CheatState::new();
        assert!(state.toggle_xray());
        assert_ne!(state.flag_bits() & XRAY_ENABLED, 0);
        assert!(!state.toggle_xray());
        assert_eq!(state.flag_bits() & XRAY_ENABLED, 0);
    }

    #[test]
    fn tick_reapplies_noclip() {
        let mut state = CheatState::new();
        state.toggle_noclip(false, false, false);
        state.ticks_until_reapply = 1;
        let actions = state.tick(false, false, 0.1, 0.05, -1);
        assert_ne!(actions & REAPPLY_NOCLIP, 0);
    }

    #[test]
    fn auto_click_respects_cps_and_clamps() {
        let mut state = CheatState::new();
        assert_eq!(state.set_auto_click_cps(0), 1);
        assert_eq!(state.set_auto_click_cps(99), 20);
        state.set_auto_click_cps(4);
        state.toggle_auto_click();
        let mut paused_actions = 0;
        for _ in 0..20 {
            paused_actions |= state.tick_with_auto_click(false, true, 0.1, 0.05, -1, false);
        }
        assert_eq!(paused_actions & AUTO_CLICK_ACTION, 0);
        let mut actions = 0;
        for _ in 0..4 {
            actions |= state.tick(false, true, 0.1, 0.05, -1);
        }
        assert_eq!(actions & AUTO_CLICK_ACTION, 0);
        actions |= state.tick(false, true, 0.1, 0.05, -1);
        assert_ne!(actions & AUTO_CLICK_ACTION, 0);
        assert!(!state.toggle_auto_click());
    }

    #[test]
    fn unchanged_settings_preserve_timers() {
        let mut state = CheatState::new();
        state.set_auto_click_cps(4);
        state.auto_click_progress = 7;
        state.ticks_until_reapply = 2;
        assert_eq!(state.set_auto_click_cps(4), 4);
        assert_eq!(state.auto_click_progress, 7);
        assert_eq!(state.ticks_until_reapply, 2);

        state.ticks_until_reapply = 2;
        assert_eq!(state.set_speed_level(1), 1);
        assert_eq!(state.ticks_until_reapply, 2);

        state.set_auto_click_cps(8);
        assert_eq!(state.auto_click_progress, 0);
        assert_eq!(state.ticks_until_reapply, REAPPLY_INTERVAL);
        state.set_speed_level(2);
        assert_eq!(state.ticks_until_reapply, REAPPLY_INTERVAL);
    }

    #[test]
    fn reach_toggle_stores_snapshot_and_reapplies() {
        let mut state = CheatState::new();
        assert!(state.toggle_reach(4.5, 3.0));
        assert_eq!(
            state.reach_snapshot,
            Some(ReachSnapshot {
                block_range: 4.5,
                entity_range: 3.0
            })
        );
        state.ticks_until_reapply = 1;
        let actions = state.tick(false, true, 0.1, 0.05, -1);
        assert_ne!(actions & REAPPLY_REACH, 0);
        assert!(!state.toggle_reach(6.0, 4.0));
        assert_eq!(state.reach_snapshot, None);
    }

    #[test]
    fn no_fall_toggle_stores_snapshot_and_reapplies() {
        let mut state = CheatState::new();
        assert!(state.toggle_no_fall(1.0));
        assert_eq!(state.no_fall_snapshot, Some(1.0));
        assert_ne!(state.flag_bits() & NO_FALL_SNAPSHOT, 0);
        state.ticks_until_reapply = 1;
        let actions = state.tick(false, true, 0.1, 0.05, -1);
        assert_ne!(actions & REAPPLY_NO_FALL, 0);
        assert!(!state.toggle_no_fall(0.0));
        assert_eq!(state.no_fall_snapshot, None);
        assert_eq!(state.flag_bits() & (NO_FALL_ENABLED | NO_FALL_SNAPSHOT), 0);
    }

    #[test]
    fn fast_break_toggle_stores_snapshot_and_reapplies() {
        let mut state = CheatState::new();
        assert!(state.toggle_fast_break(1.0));
        assert_eq!(state.fast_break_snapshot, Some(1.0));
        assert_ne!(state.flag_bits() & FAST_BREAK_SNAPSHOT, 0);
        state.ticks_until_reapply = 1;
        let actions = state.tick(false, true, 0.1, 0.05, -1);
        assert_ne!(actions & REAPPLY_FAST_BREAK, 0);
        assert!(!state.toggle_fast_break(3.0));
        assert_eq!(state.fast_break_snapshot, None);
        assert_eq!(
            state.flag_bits() & (FAST_BREAK_ENABLED | FAST_BREAK_SNAPSHOT),
            0
        );
    }

    #[test]
    fn auto_sprint_toggle_updates_flags() {
        let mut state = CheatState::new();
        assert!(state.toggle_auto_sprint());
        assert_ne!(state.flag_bits() & AUTO_SPRINT_ENABLED, 0);
        assert!(!state.toggle_auto_sprint());
        assert_eq!(state.flag_bits() & AUTO_SPRINT_ENABLED, 0);
    }

    #[test]
    fn high_jump_toggle_stores_snapshot_and_reapplies() {
        let mut state = CheatState::new();
        assert!(state.toggle_high_jump(0.42));
        assert_eq!(state.high_jump_snapshot, Some(0.42));
        assert_ne!(state.flag_bits() & HIGH_JUMP_SNAPSHOT, 0);
        state.ticks_until_reapply = 1;
        let actions = state.tick(false, true, 0.1, 0.05, -1);
        assert_ne!(actions & REAPPLY_HIGH_JUMP, 0);
        assert!(!state.toggle_high_jump(0.63));
        assert_eq!(state.high_jump_snapshot, None);
        assert_eq!(
            state.flag_bits() & (HIGH_JUMP_ENABLED | HIGH_JUMP_SNAPSHOT),
            0
        );
    }

    #[test]
    fn step_toggle_stores_snapshot_and_reapplies() {
        let mut state = CheatState::new();
        assert!(state.toggle_step(0.6));
        assert_eq!(state.step_snapshot, Some(0.6));
        assert_ne!(state.flag_bits() & STEP_SNAPSHOT, 0);
        state.ticks_until_reapply = 1;
        let actions = state.tick(false, true, 0.1, 0.05, -1);
        assert_ne!(actions & REAPPLY_STEP, 0);
        assert!(!state.toggle_step(2.0));
        assert_eq!(state.step_snapshot, None);
        assert_eq!(state.flag_bits() & (STEP_ENABLED | STEP_SNAPSHOT), 0);
    }

    #[test]
    fn fake_lag_toggle_updates_extended_flags() {
        let mut state = CheatState::new();
        assert!(state.toggle_fake_lag());
        assert_ne!(state.extended_flag_bits() & FAKE_LAG_ENABLED, 0);
        assert!(!state.toggle_fake_lag());
        assert_eq!(state.extended_flag_bits() & FAKE_LAG_ENABLED, 0);
    }

    #[test]
    fn entity_esp_toggle_updates_extended_flags() {
        let mut state = CheatState::new();
        assert!(state.toggle_entity_esp());
        assert_ne!(state.extended_flag_bits() & ENTITY_ESP_ENABLED, 0);
        assert!(!state.toggle_entity_esp());
        assert_eq!(state.extended_flag_bits() & ENTITY_ESP_ENABLED, 0);
    }

    #[test]
    fn block_esp_toggle_updates_extended_flags() {
        let mut state = CheatState::new();
        assert!(state.toggle_block_esp());
        assert_ne!(state.extended_flag_bits() & BLOCK_ESP_ENABLED, 0);
        assert!(!state.toggle_block_esp());
        assert_eq!(state.extended_flag_bits() & BLOCK_ESP_ENABLED, 0);
    }

    #[test]
    fn freecam_toggle_updates_extended_flags() {
        let mut state = CheatState::new();
        assert!(state.toggle_freecam());
        assert_ne!(state.extended_flag_bits() & FREECAM_ENABLED, 0);
        assert!(state.any_enabled());
        assert!(!state.toggle_freecam());
        assert_eq!(state.extended_flag_bits() & FREECAM_ENABLED, 0);
    }

    #[test]
    fn automation_toggles_use_extended_flags() {
        let mut state = CheatState::new();
        let toggles: [(ToggleFn, jlong); 16] = [
            (CheatState::toggle_auto_crit, AUTO_CRIT_ENABLED),
            (
                CheatState::toggle_auto_breach_swap,
                AUTO_BREACH_SWAP_ENABLED,
            ),
            (CheatState::toggle_auto_mace, AUTO_MACE_ENABLED),
            (CheatState::toggle_auto_eat, AUTO_EAT_ENABLED),
            (CheatState::toggle_auto_totem, AUTO_TOTEM_ENABLED),
            (CheatState::toggle_inv_move, INV_MOVE_ENABLED),
            (CheatState::toggle_hitbox_size, HITBOX_SIZE_ENABLED),
            (CheatState::toggle_auto_attack, AUTO_ATTACK_ENABLED),
            (CheatState::toggle_auto_craft, AUTO_CRAFT_ENABLED),
            (CheatState::toggle_auto_stun_slam, AUTO_STUN_SLAM_ENABLED),
            (CheatState::toggle_aim_assist, AIM_ASSIST_ENABLED),
            (CheatState::toggle_anti_hunger, ANTI_HUNGER_ENABLED),
            (CheatState::toggle_no_fog, NO_FOG_ENABLED),
            (CheatState::toggle_auto_respawn, AUTO_RESPAWN_ENABLED),
            (CheatState::toggle_anti_afk, ANTI_AFK_ENABLED),
            (CheatState::toggle_auto_gap, AUTO_GAP_ENABLED),
        ];
        for (toggle, flag) in toggles {
            assert!(toggle(&mut state));
            assert_ne!(state.extended_flag_bits() & flag, 0);
            assert!(!toggle(&mut state));
            assert_eq!(state.extended_flag_bits() & flag, 0);
        }
    }

    #[test]
    fn reset_clears_automation_flags() {
        let mut state = CheatState::new();
        state.toggle_auto_crit();
        state.toggle_auto_breach_swap();
        state.toggle_auto_mace();
        state.toggle_auto_eat();
        state.toggle_auto_totem();
        state.toggle_inv_move();
        state.toggle_hitbox_size();
        state.toggle_auto_attack();
        state.toggle_auto_craft();
        state.toggle_auto_stun_slam();
        state.toggle_aim_assist();
        state.toggle_anti_hunger();
        state.toggle_no_fog();
        state.toggle_auto_respawn();
        state.toggle_anti_afk();
        state.toggle_auto_gap();
        state.toggle_freecam();
        assert!(state.any_enabled());
        state.reset();
        assert_eq!(state.extended_flag_bits(), 0);
        assert!(!state.any_enabled());
    }

    #[test]
    fn reset_preserves_auto_click_cps() {
        let mut state = CheatState::new();
        state.set_auto_click_cps(20);
        state.toggle_auto_click();
        state.toggle_reach(4.5, 3.0);
        state.reset();
        assert_eq!(state.auto_click_cps, 20);
        assert_eq!(state.auto_click_progress, 0);
        assert_eq!(state.flag_bits(), 0);
    }

    #[test]
    fn speed_snapshot_packing_preserves_float_bits() {
        let snapshot = SpeedSnapshot {
            movement_speed: 0.1,
            flying_speed: 0.05,
        };
        let packed = pack_speed_snapshot(snapshot) as u64;
        assert_eq!((packed >> 32) as u32, snapshot.movement_speed.to_bits());
        assert_eq!(packed as u32, snapshot.flying_speed.to_bits());
    }

    #[test]
    fn speed_levels_are_adjustable_and_clamped() {
        let mut state = CheatState::new();
        assert_eq!(state.speed_multiplier(), 2.5);
        assert_eq!(state.set_speed_level(2), 2);
        assert_eq!(state.speed_multiplier(), 5.0);
        assert_eq!(state.set_speed_level(99), 3);
        assert_eq!(state.speed_multiplier(), 10.0);
        assert_eq!(state.set_speed_level(-1), 0);
        assert_eq!(state.speed_multiplier(), 1.5);
    }

    #[test]
    fn reset_preserves_speed_level() {
        let mut state = CheatState::new();
        state.set_speed_level(3);
        state.toggle_speed(0.1, 0.05);
        state.reset();
        assert_eq!(state.speed_multiplier(), 10.0);
        assert_eq!(state.flag_bits(), 0);
    }

    #[test]
    fn reset_clears_all_state() {
        let mut state = CheatState::new();
        state.toggle_fly(false, false);
        state.toggle_speed(0.1, 0.05);
        state.toggle_fullbright();
        state.toggle_noclip(false, false, false);
        state.toggle_xray();
        state.toggle_auto_click();
        state.toggle_reach(4.5, 3.0);
        state.toggle_no_fall(1.0);
        state.toggle_fast_break(1.0);
        state.toggle_auto_sprint();
        state.toggle_high_jump(0.42);
        state.toggle_step(0.6);
        state.toggle_fake_lag();
        state.toggle_entity_esp();
        state.toggle_block_esp();
        state.toggle_auto_stun_slam();
        state.toggle_aim_assist();
        state.toggle_anti_hunger();
        state.toggle_no_fog();
        state.toggle_auto_respawn();
        state.toggle_anti_afk();
        state.toggle_auto_gap();
        state.toggle_freecam();
        state.reset();
        assert_eq!(state.flag_bits(), 0);
        assert_eq!(state.extended_flag_bits(), 0);
        assert_eq!(state.ticks_until_reapply, 0);
        assert!(!state.any_enabled());
    }
}
