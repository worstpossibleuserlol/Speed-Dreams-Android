# Photorealism expansion: 1,000 implementation targets

**Status: planned work, not 1,000 shipped features.** This catalogue is a deliberately granular engineering specification for the next expansion. Every item must pass the project acceptance gates before it can be marked complete.

The project currently has a 200-entry CC0 diffuse-material catalogue and verified metadata for 73 car packages and 74 track packages. Those counts are not 1,000 new playable features. The existing renderer is still the legacy SSG/GL4ES path; the PBR shaders are prototypes. Do not represent this task list as a finished Forza- or Unreal-quality runtime.

## Completion rules

Each numbered item starts unchecked. Only change an item to complete after its relevant code or source asset is committed, licensing is recorded, automated tests pass, the Android ARM64 build passes, and the feature is demonstrated or measured in-game. Physical-device stability and sustained performance remain separate release gates.

### 01. Physically based material library

0001. [ ] Record licensed source and native dimensions for car-paint albedo.
0002. [ ] Validate colour space, channel range and image integrity for car-paint albedo.
0003. [ ] Generate correct mip chains and compression profiles for car-paint albedo.
0004. [ ] Add import metadata and deterministic material assignment for car-paint albedo.
0005. [ ] Add close-up and distance visual regression scenes for car-paint albedo.
0006. [ ] Record licensed source and native dimensions for car-paint normal.
0007. [ ] Validate colour space, channel range and image integrity for car-paint normal.
0008. [ ] Generate correct mip chains and compression profiles for car-paint normal.
0009. [ ] Add import metadata and deterministic material assignment for car-paint normal.
0010. [ ] Add close-up and distance visual regression scenes for car-paint normal.
0011. [ ] Record licensed source and native dimensions for paint roughness.
0012. [ ] Validate colour space, channel range and image integrity for paint roughness.
0013. [ ] Generate correct mip chains and compression profiles for paint roughness.
0014. [ ] Add import metadata and deterministic material assignment for paint roughness.
0015. [ ] Add close-up and distance visual regression scenes for paint roughness.
0016. [ ] Record licensed source and native dimensions for metallic trim.
0017. [ ] Validate colour space, channel range and image integrity for metallic trim.
0018. [ ] Generate correct mip chains and compression profiles for metallic trim.
0019. [ ] Add import metadata and deterministic material assignment for metallic trim.
0020. [ ] Add close-up and distance visual regression scenes for metallic trim.
0021. [ ] Record licensed source and native dimensions for ambient-occlusion masks.
0022. [ ] Validate colour space, channel range and image integrity for ambient-occlusion masks.
0023. [ ] Generate correct mip chains and compression profiles for ambient-occlusion masks.
0024. [ ] Add import metadata and deterministic material assignment for ambient-occlusion masks.
0025. [ ] Add close-up and distance visual regression scenes for ambient-occlusion masks.
0026. [ ] Record licensed source and native dimensions for carbon-fibre weave.
0027. [ ] Validate colour space, channel range and image integrity for carbon-fibre weave.
0028. [ ] Generate correct mip chains and compression profiles for carbon-fibre weave.
0029. [ ] Add import metadata and deterministic material assignment for carbon-fibre weave.
0030. [ ] Add close-up and distance visual regression scenes for carbon-fibre weave.
0031. [ ] Record licensed source and native dimensions for rubber tread maps.
0032. [ ] Validate colour space, channel range and image integrity for rubber tread maps.
0033. [ ] Generate correct mip chains and compression profiles for rubber tread maps.
0034. [ ] Add import metadata and deterministic material assignment for rubber tread maps.
0035. [ ] Add close-up and distance visual regression scenes for rubber tread maps.
0036. [ ] Record licensed source and native dimensions for glass opacity maps.
0037. [ ] Validate colour space, channel range and image integrity for glass opacity maps.
0038. [ ] Generate correct mip chains and compression profiles for glass opacity maps.
0039. [ ] Add import metadata and deterministic material assignment for glass opacity maps.
0040. [ ] Add close-up and distance visual regression scenes for glass opacity maps.
0041. [ ] Record licensed source and native dimensions for clearcoat response maps.
0042. [ ] Validate colour space, channel range and image integrity for clearcoat response maps.
0043. [ ] Generate correct mip chains and compression profiles for clearcoat response maps.
0044. [ ] Add import metadata and deterministic material assignment for clearcoat response maps.
0045. [ ] Add close-up and distance visual regression scenes for clearcoat response maps.
0046. [ ] Record licensed source and native dimensions for track-surface decals.
0047. [ ] Validate colour space, channel range and image integrity for track-surface decals.
0048. [ ] Generate correct mip chains and compression profiles for track-surface decals.
0049. [ ] Add import metadata and deterministic material assignment for track-surface decals.
0050. [ ] Add close-up and distance visual regression scenes for track-surface decals.

### 02. Texture resolution and streaming

0051. [ ] Set source-resolution tiers and memory budgets for hero-car body textures.
0052. [ ] Add tiled residency and asynchronous loading for hero-car body textures.
0053. [ ] Validate mip selection and anisotropic sampling for hero-car body textures.
0054. [ ] Add cache eviction and device-loss recovery for hero-car body textures.
0055. [ ] Stress-test streaming while moving between distant scenes with hero-car body textures.
0056. [ ] Set source-resolution tiers and memory budgets for wheel and brake textures.
0057. [ ] Add tiled residency and asynchronous loading for wheel and brake textures.
0058. [ ] Validate mip selection and anisotropic sampling for wheel and brake textures.
0059. [ ] Add cache eviction and device-loss recovery for wheel and brake textures.
0060. [ ] Stress-test streaming while moving between distant scenes with wheel and brake textures.
0061. [ ] Set source-resolution tiers and memory budgets for cockpit interior textures.
0062. [ ] Add tiled residency and asynchronous loading for cockpit interior textures.
0063. [ ] Validate mip selection and anisotropic sampling for cockpit interior textures.
0064. [ ] Add cache eviction and device-loss recovery for cockpit interior textures.
0065. [ ] Stress-test streaming while moving between distant scenes with cockpit interior textures.
0066. [ ] Set source-resolution tiers and memory budgets for windshield and mirror textures.
0067. [ ] Add tiled residency and asynchronous loading for windshield and mirror textures.
0068. [ ] Validate mip selection and anisotropic sampling for windshield and mirror textures.
0069. [ ] Add cache eviction and device-loss recovery for windshield and mirror textures.
0070. [ ] Stress-test streaming while moving between distant scenes with windshield and mirror textures.
0071. [ ] Set source-resolution tiers and memory budgets for race asphalt textures.
0072. [ ] Add tiled residency and asynchronous loading for race asphalt textures.
0073. [ ] Validate mip selection and anisotropic sampling for race asphalt textures.
0074. [ ] Add cache eviction and device-loss recovery for race asphalt textures.
0075. [ ] Stress-test streaming while moving between distant scenes with race asphalt textures.
0076. [ ] Set source-resolution tiers and memory budgets for kerb and barrier textures.
0077. [ ] Add tiled residency and asynchronous loading for kerb and barrier textures.
0078. [ ] Validate mip selection and anisotropic sampling for kerb and barrier textures.
0079. [ ] Add cache eviction and device-loss recovery for kerb and barrier textures.
0080. [ ] Stress-test streaming while moving between distant scenes with kerb and barrier textures.
0081. [ ] Set source-resolution tiers and memory budgets for terrain and gravel textures.
0082. [ ] Add tiled residency and asynchronous loading for terrain and gravel textures.
0083. [ ] Validate mip selection and anisotropic sampling for terrain and gravel textures.
0084. [ ] Add cache eviction and device-loss recovery for terrain and gravel textures.
0085. [ ] Stress-test streaming while moving between distant scenes with terrain and gravel textures.
0086. [ ] Set source-resolution tiers and memory budgets for vegetation atlases.
0087. [ ] Add tiled residency and asynchronous loading for vegetation atlases.
0088. [ ] Validate mip selection and anisotropic sampling for vegetation atlases.
0089. [ ] Add cache eviction and device-loss recovery for vegetation atlases.
0090. [ ] Stress-test streaming while moving between distant scenes with vegetation atlases.
0091. [ ] Set source-resolution tiers and memory budgets for trackside prop textures.
0092. [ ] Add tiled residency and asynchronous loading for trackside prop textures.
0093. [ ] Validate mip selection and anisotropic sampling for trackside prop textures.
0094. [ ] Add cache eviction and device-loss recovery for trackside prop textures.
0095. [ ] Stress-test streaming while moving between distant scenes with trackside prop textures.
0096. [ ] Set source-resolution tiers and memory budgets for sky and environment maps.
0097. [ ] Add tiled residency and asynchronous loading for sky and environment maps.
0098. [ ] Validate mip selection and anisotropic sampling for sky and environment maps.
0099. [ ] Add cache eviction and device-loss recovery for sky and environment maps.
0100. [ ] Stress-test streaming while moving between distant scenes with sky and environment maps.

### 03. Vehicle exterior geometry

0101. [ ] Audit real-world proportions and mesh topology for front bumper assembly.
0102. [ ] Add correct pivots, normals and tangent-space data for front bumper assembly.
0103. [ ] Create separate material slots and UV validation for front bumper assembly.
0104. [ ] Create near, medium and far LODs for front bumper assembly.
0105. [ ] Add silhouette, collision and in-game import checks for front bumper assembly.
0106. [ ] Audit real-world proportions and mesh topology for rear bumper assembly.
0107. [ ] Add correct pivots, normals and tangent-space data for rear bumper assembly.
0108. [ ] Create separate material slots and UV validation for rear bumper assembly.
0109. [ ] Create near, medium and far LODs for rear bumper assembly.
0110. [ ] Add silhouette, collision and in-game import checks for rear bumper assembly.
0111. [ ] Audit real-world proportions and mesh topology for bonnet and hood seams.
0112. [ ] Add correct pivots, normals and tangent-space data for bonnet and hood seams.
0113. [ ] Create separate material slots and UV validation for bonnet and hood seams.
0114. [ ] Create near, medium and far LODs for bonnet and hood seams.
0115. [ ] Add silhouette, collision and in-game import checks for bonnet and hood seams.
0116. [ ] Audit real-world proportions and mesh topology for door and panel gaps.
0117. [ ] Add correct pivots, normals and tangent-space data for door and panel gaps.
0118. [ ] Create separate material slots and UV validation for door and panel gaps.
0119. [ ] Create near, medium and far LODs for door and panel gaps.
0120. [ ] Add silhouette, collision and in-game import checks for door and panel gaps.
0121. [ ] Audit real-world proportions and mesh topology for front grille and mesh.
0122. [ ] Add correct pivots, normals and tangent-space data for front grille and mesh.
0123. [ ] Create separate material slots and UV validation for front grille and mesh.
0124. [ ] Create near, medium and far LODs for front grille and mesh.
0125. [ ] Add silhouette, collision and in-game import checks for front grille and mesh.
0126. [ ] Audit real-world proportions and mesh topology for side mirrors and mounts.
0127. [ ] Add correct pivots, normals and tangent-space data for side mirrors and mounts.
0128. [ ] Create separate material slots and UV validation for side mirrors and mounts.
0129. [ ] Create near, medium and far LODs for side mirrors and mounts.
0130. [ ] Add silhouette, collision and in-game import checks for side mirrors and mounts.
0131. [ ] Audit real-world proportions and mesh topology for underbody panels.
0132. [ ] Add correct pivots, normals and tangent-space data for underbody panels.
0133. [ ] Create separate material slots and UV validation for underbody panels.
0134. [ ] Create near, medium and far LODs for underbody panels.
0135. [ ] Add silhouette, collision and in-game import checks for underbody panels.
0136. [ ] Audit real-world proportions and mesh topology for wheel-well liners.
0137. [ ] Add correct pivots, normals and tangent-space data for wheel-well liners.
0138. [ ] Create separate material slots and UV validation for wheel-well liners.
0139. [ ] Create near, medium and far LODs for wheel-well liners.
0140. [ ] Add silhouette, collision and in-game import checks for wheel-well liners.
0141. [ ] Audit real-world proportions and mesh topology for exhaust and diffuser.
0142. [ ] Add correct pivots, normals and tangent-space data for exhaust and diffuser.
0143. [ ] Create separate material slots and UV validation for exhaust and diffuser.
0144. [ ] Create near, medium and far LODs for exhaust and diffuser.
0145. [ ] Add silhouette, collision and in-game import checks for exhaust and diffuser.
0146. [ ] Audit real-world proportions and mesh topology for spoiler and aero surfaces.
0147. [ ] Add correct pivots, normals and tangent-space data for spoiler and aero surfaces.
0148. [ ] Create separate material slots and UV validation for spoiler and aero surfaces.
0149. [ ] Create near, medium and far LODs for spoiler and aero surfaces.
0150. [ ] Add silhouette, collision and in-game import checks for spoiler and aero surfaces.

### 04. Cockpit, windshield and driver

0151. [ ] Define accurate geometry, scale and attachment points for front windshield glass.
0152. [ ] Add rain, dust and dirt response parameters for front windshield glass.
0153. [ ] Validate reflections, transparency and visibility for front windshield glass.
0154. [ ] Add animation, camera and input interaction tests for front windshield glass.
0155. [ ] Profile draw calls and visual artifacts for front windshield glass.
0156. [ ] Define accurate geometry, scale and attachment points for side-window glass.
0157. [ ] Add rain, dust and dirt response parameters for side-window glass.
0158. [ ] Validate reflections, transparency and visibility for side-window glass.
0159. [ ] Add animation, camera and input interaction tests for side-window glass.
0160. [ ] Profile draw calls and visual artifacts for side-window glass.
0161. [ ] Define accurate geometry, scale and attachment points for rear-window glass.
0162. [ ] Add rain, dust and dirt response parameters for rear-window glass.
0163. [ ] Validate reflections, transparency and visibility for rear-window glass.
0164. [ ] Add animation, camera and input interaction tests for rear-window glass.
0165. [ ] Profile draw calls and visual artifacts for rear-window glass.
0166. [ ] Define accurate geometry, scale and attachment points for windshield wiper blades.
0167. [ ] Add rain, dust and dirt response parameters for windshield wiper blades.
0168. [ ] Validate reflections, transparency and visibility for windshield wiper blades.
0169. [ ] Add animation, camera and input interaction tests for windshield wiper blades.
0170. [ ] Profile draw calls and visual artifacts for windshield wiper blades.
0171. [ ] Define accurate geometry, scale and attachment points for wiper motor and sweep timing.
0172. [ ] Add rain, dust and dirt response parameters for wiper motor and sweep timing.
0173. [ ] Validate reflections, transparency and visibility for wiper motor and sweep timing.
0174. [ ] Add animation, camera and input interaction tests for wiper motor and sweep timing.
0175. [ ] Profile draw calls and visual artifacts for wiper motor and sweep timing.
0176. [ ] Define accurate geometry, scale and attachment points for mirror glass.
0177. [ ] Add rain, dust and dirt response parameters for mirror glass.
0178. [ ] Validate reflections, transparency and visibility for mirror glass.
0179. [ ] Add animation, camera and input interaction tests for mirror glass.
0180. [ ] Profile draw calls and visual artifacts for mirror glass.
0181. [ ] Define accurate geometry, scale and attachment points for dashboard instruments.
0182. [ ] Add rain, dust and dirt response parameters for dashboard instruments.
0183. [ ] Validate reflections, transparency and visibility for dashboard instruments.
0184. [ ] Add animation, camera and input interaction tests for dashboard instruments.
0185. [ ] Profile draw calls and visual artifacts for dashboard instruments.
0186. [ ] Define accurate geometry, scale and attachment points for steering wheel controls.
0187. [ ] Add rain, dust and dirt response parameters for steering wheel controls.
0188. [ ] Validate reflections, transparency and visibility for steering wheel controls.
0189. [ ] Add animation, camera and input interaction tests for steering wheel controls.
0190. [ ] Profile draw calls and visual artifacts for steering wheel controls.
0191. [ ] Define accurate geometry, scale and attachment points for seat and harness geometry.
0192. [ ] Add rain, dust and dirt response parameters for seat and harness geometry.
0193. [ ] Validate reflections, transparency and visibility for seat and harness geometry.
0194. [ ] Add animation, camera and input interaction tests for seat and harness geometry.
0195. [ ] Profile draw calls and visual artifacts for seat and harness geometry.
0196. [ ] Define accurate geometry, scale and attachment points for driver hands and animations.
0197. [ ] Add rain, dust and dirt response parameters for driver hands and animations.
0198. [ ] Validate reflections, transparency and visibility for driver hands and animations.
0199. [ ] Add animation, camera and input interaction tests for driver hands and animations.
0200. [ ] Profile draw calls and visual artifacts for driver hands and animations.

### 05. Lighting and shadowing

0201. [ ] Specify physically plausible intensity and colour for sun and sky lighting.
0202. [ ] Implement mobile-safe update and culling rules for sun and sky lighting.
0203. [ ] Add shadow bias, filtering and acne regression tests for sun and sky lighting.
0204. [ ] Validate day, dusk, night and weather transitions for sun and sky lighting.
0205. [ ] Measure frame-time cost at minimum target resolution for sun and sky lighting.
0206. [ ] Specify physically plausible intensity and colour for headlight low beams.
0207. [ ] Implement mobile-safe update and culling rules for headlight low beams.
0208. [ ] Add shadow bias, filtering and acne regression tests for headlight low beams.
0209. [ ] Validate day, dusk, night and weather transitions for headlight low beams.
0210. [ ] Measure frame-time cost at minimum target resolution for headlight low beams.
0211. [ ] Specify physically plausible intensity and colour for headlight high beams.
0212. [ ] Implement mobile-safe update and culling rules for headlight high beams.
0213. [ ] Add shadow bias, filtering and acne regression tests for headlight high beams.
0214. [ ] Validate day, dusk, night and weather transitions for headlight high beams.
0215. [ ] Measure frame-time cost at minimum target resolution for headlight high beams.
0216. [ ] Specify physically plausible intensity and colour for rear running lights.
0217. [ ] Implement mobile-safe update and culling rules for rear running lights.
0218. [ ] Add shadow bias, filtering and acne regression tests for rear running lights.
0219. [ ] Validate day, dusk, night and weather transitions for rear running lights.
0220. [ ] Measure frame-time cost at minimum target resolution for rear running lights.
0221. [ ] Specify physically plausible intensity and colour for brake and reverse lights.
0222. [ ] Implement mobile-safe update and culling rules for brake and reverse lights.
0223. [ ] Add shadow bias, filtering and acne regression tests for brake and reverse lights.
0224. [ ] Validate day, dusk, night and weather transitions for brake and reverse lights.
0225. [ ] Measure frame-time cost at minimum target resolution for brake and reverse lights.
0226. [ ] Specify physically plausible intensity and colour for indicator lamps.
0227. [ ] Implement mobile-safe update and culling rules for indicator lamps.
0228. [ ] Add shadow bias, filtering and acne regression tests for indicator lamps.
0229. [ ] Validate day, dusk, night and weather transitions for indicator lamps.
0230. [ ] Measure frame-time cost at minimum target resolution for indicator lamps.
0231. [ ] Specify physically plausible intensity and colour for wheel contact shadows.
0232. [ ] Implement mobile-safe update and culling rules for wheel contact shadows.
0233. [ ] Add shadow bias, filtering and acne regression tests for wheel contact shadows.
0234. [ ] Validate day, dusk, night and weather transitions for wheel contact shadows.
0235. [ ] Measure frame-time cost at minimum target resolution for wheel contact shadows.
0236. [ ] Specify physically plausible intensity and colour for car body shadows.
0237. [ ] Implement mobile-safe update and culling rules for car body shadows.
0238. [ ] Add shadow bias, filtering and acne regression tests for car body shadows.
0239. [ ] Validate day, dusk, night and weather transitions for car body shadows.
0240. [ ] Measure frame-time cost at minimum target resolution for car body shadows.
0241. [ ] Specify physically plausible intensity and colour for trackside cast shadows.
0242. [ ] Implement mobile-safe update and culling rules for trackside cast shadows.
0243. [ ] Add shadow bias, filtering and acne regression tests for trackside cast shadows.
0244. [ ] Validate day, dusk, night and weather transitions for trackside cast shadows.
0245. [ ] Measure frame-time cost at minimum target resolution for trackside cast shadows.
0246. [ ] Specify physically plausible intensity and colour for night-time light pools.
0247. [ ] Implement mobile-safe update and culling rules for night-time light pools.
0248. [ ] Add shadow bias, filtering and acne regression tests for night-time light pools.
0249. [ ] Validate day, dusk, night and weather transitions for night-time light pools.
0250. [ ] Measure frame-time cost at minimum target resolution for night-time light pools.

### 06. Reflections and environment response

0251. [ ] Choose a renderer-compatible reflection method for car-paint environment response.
0252. [ ] Add roughness-aware sampling and fallback behaviour for car-paint environment response.
0253. [ ] Validate camera movement, clipping and temporal stability for car-paint environment response.
0254. [ ] Add quality tiers without silently removing the effect from car-paint environment response.
0255. [ ] Capture GPU and memory measurements for car-paint environment response.
0256. [ ] Choose a renderer-compatible reflection method for clearcoat reflections.
0257. [ ] Add roughness-aware sampling and fallback behaviour for clearcoat reflections.
0258. [ ] Validate camera movement, clipping and temporal stability for clearcoat reflections.
0259. [ ] Add quality tiers without silently removing the effect from clearcoat reflections.
0260. [ ] Capture GPU and memory measurements for clearcoat reflections.
0261. [ ] Choose a renderer-compatible reflection method for windshield reflections.
0262. [ ] Add roughness-aware sampling and fallback behaviour for windshield reflections.
0263. [ ] Validate camera movement, clipping and temporal stability for windshield reflections.
0264. [ ] Add quality tiers without silently removing the effect from windshield reflections.
0265. [ ] Capture GPU and memory measurements for windshield reflections.
0266. [ ] Choose a renderer-compatible reflection method for side-mirror reflections.
0267. [ ] Add roughness-aware sampling and fallback behaviour for side-mirror reflections.
0268. [ ] Validate camera movement, clipping and temporal stability for side-mirror reflections.
0269. [ ] Add quality tiers without silently removing the effect from side-mirror reflections.
0270. [ ] Capture GPU and memory measurements for side-mirror reflections.
0271. [ ] Choose a renderer-compatible reflection method for wet-road reflections.
0272. [ ] Add roughness-aware sampling and fallback behaviour for wet-road reflections.
0273. [ ] Validate camera movement, clipping and temporal stability for wet-road reflections.
0274. [ ] Add quality tiers without silently removing the effect from wet-road reflections.
0275. [ ] Capture GPU and memory measurements for wet-road reflections.
0276. [ ] Choose a renderer-compatible reflection method for puddle reflections.
0277. [ ] Add roughness-aware sampling and fallback behaviour for puddle reflections.
0278. [ ] Validate camera movement, clipping and temporal stability for puddle reflections.
0279. [ ] Add quality tiers without silently removing the effect from puddle reflections.
0280. [ ] Capture GPU and memory measurements for puddle reflections.
0281. [ ] Choose a renderer-compatible reflection method for metal barrier reflections.
0282. [ ] Add roughness-aware sampling and fallback behaviour for metal barrier reflections.
0283. [ ] Validate camera movement, clipping and temporal stability for metal barrier reflections.
0284. [ ] Add quality tiers without silently removing the effect from metal barrier reflections.
0285. [ ] Capture GPU and memory measurements for metal barrier reflections.
0286. [ ] Choose a renderer-compatible reflection method for wheel alloy reflections.
0287. [ ] Add roughness-aware sampling and fallback behaviour for wheel alloy reflections.
0288. [ ] Validate camera movement, clipping and temporal stability for wheel alloy reflections.
0289. [ ] Add quality tiers without silently removing the effect from wheel alloy reflections.
0290. [ ] Capture GPU and memory measurements for wheel alloy reflections.
0291. [ ] Choose a renderer-compatible reflection method for cockpit trim reflections.
0292. [ ] Add roughness-aware sampling and fallback behaviour for cockpit trim reflections.
0293. [ ] Validate camera movement, clipping and temporal stability for cockpit trim reflections.
0294. [ ] Add quality tiers without silently removing the effect from cockpit trim reflections.
0295. [ ] Capture GPU and memory measurements for cockpit trim reflections.
0296. [ ] Choose a renderer-compatible reflection method for skybox and HDR environment.
0297. [ ] Add roughness-aware sampling and fallback behaviour for skybox and HDR environment.
0298. [ ] Validate camera movement, clipping and temporal stability for skybox and HDR environment.
0299. [ ] Add quality tiers without silently removing the effect from skybox and HDR environment.
0300. [ ] Capture GPU and memory measurements for skybox and HDR environment.

### 07. Track geometry and racing surfaces

0301. [ ] Audit dimensions, surface continuity and collision for main asphalt racing line.
0302. [ ] Add high-detail geometry and material boundaries for main asphalt racing line.
0303. [ ] Define dry, damp and standing-water parameters for main asphalt racing line.
0304. [ ] Add normals, decals, wear and distance LODs for main asphalt racing line.
0305. [ ] Run lap, off-track and wet-condition regression scenes on main asphalt racing line.
0306. [ ] Audit dimensions, surface continuity and collision for alternate asphalt patches.
0307. [ ] Add high-detail geometry and material boundaries for alternate asphalt patches.
0308. [ ] Define dry, damp and standing-water parameters for alternate asphalt patches.
0309. [ ] Add normals, decals, wear and distance LODs for alternate asphalt patches.
0310. [ ] Run lap, off-track and wet-condition regression scenes on alternate asphalt patches.
0311. [ ] Audit dimensions, surface continuity and collision for pit-lane surface.
0312. [ ] Add high-detail geometry and material boundaries for pit-lane surface.
0313. [ ] Define dry, damp and standing-water parameters for pit-lane surface.
0314. [ ] Add normals, decals, wear and distance LODs for pit-lane surface.
0315. [ ] Run lap, off-track and wet-condition regression scenes on pit-lane surface.
0316. [ ] Audit dimensions, surface continuity and collision for start grid markings.
0317. [ ] Add high-detail geometry and material boundaries for start grid markings.
0318. [ ] Define dry, damp and standing-water parameters for start grid markings.
0319. [ ] Add normals, decals, wear and distance LODs for start grid markings.
0320. [ ] Run lap, off-track and wet-condition regression scenes on start grid markings.
0321. [ ] Audit dimensions, surface continuity and collision for kerb profiles.
0322. [ ] Add high-detail geometry and material boundaries for kerb profiles.
0323. [ ] Define dry, damp and standing-water parameters for kerb profiles.
0324. [ ] Add normals, decals, wear and distance LODs for kerb profiles.
0325. [ ] Run lap, off-track and wet-condition regression scenes on kerb profiles.
0326. [ ] Audit dimensions, surface continuity and collision for runoff asphalt.
0327. [ ] Add high-detail geometry and material boundaries for runoff asphalt.
0328. [ ] Define dry, damp and standing-water parameters for runoff asphalt.
0329. [ ] Add normals, decals, wear and distance LODs for runoff asphalt.
0330. [ ] Run lap, off-track and wet-condition regression scenes on runoff asphalt.
0331. [ ] Audit dimensions, surface continuity and collision for gravel traps.
0332. [ ] Add high-detail geometry and material boundaries for gravel traps.
0333. [ ] Define dry, damp and standing-water parameters for gravel traps.
0334. [ ] Add normals, decals, wear and distance LODs for gravel traps.
0335. [ ] Run lap, off-track and wet-condition regression scenes on gravel traps.
0336. [ ] Audit dimensions, surface continuity and collision for grass verges.
0337. [ ] Add high-detail geometry and material boundaries for grass verges.
0338. [ ] Define dry, damp and standing-water parameters for grass verges.
0339. [ ] Add normals, decals, wear and distance LODs for grass verges.
0340. [ ] Run lap, off-track and wet-condition regression scenes on grass verges.
0341. [ ] Audit dimensions, surface continuity and collision for drainage channels.
0342. [ ] Add high-detail geometry and material boundaries for drainage channels.
0343. [ ] Define dry, damp and standing-water parameters for drainage channels.
0344. [ ] Add normals, decals, wear and distance LODs for drainage channels.
0345. [ ] Run lap, off-track and wet-condition regression scenes on drainage channels.
0346. [ ] Audit dimensions, surface continuity and collision for bridge and tunnel joints.
0347. [ ] Add high-detail geometry and material boundaries for bridge and tunnel joints.
0348. [ ] Define dry, damp and standing-water parameters for bridge and tunnel joints.
0349. [ ] Add normals, decals, wear and distance LODs for bridge and tunnel joints.
0350. [ ] Run lap, off-track and wet-condition regression scenes on bridge and tunnel joints.

### 08. Trackside world and scenery

0351. [ ] Create licensed source and scale validation for roadside trees.
0352. [ ] Add collision, placement and clipping rules for roadside trees.
0353. [ ] Create instancing and distance-LOD variants for roadside trees.
0354. [ ] Add weathering, colour variation and material assignments for roadside trees.
0355. [ ] Validate visibility, overdraw and pop-in while driving past roadside trees.
0356. [ ] Create licensed source and scale validation for grass and ground cover.
0357. [ ] Add collision, placement and clipping rules for grass and ground cover.
0358. [ ] Create instancing and distance-LOD variants for grass and ground cover.
0359. [ ] Add weathering, colour variation and material assignments for grass and ground cover.
0360. [ ] Validate visibility, overdraw and pop-in while driving past grass and ground cover.
0361. [ ] Create licensed source and scale validation for shrubs and hedges.
0362. [ ] Add collision, placement and clipping rules for shrubs and hedges.
0363. [ ] Create instancing and distance-LOD variants for shrubs and hedges.
0364. [ ] Add weathering, colour variation and material assignments for shrubs and hedges.
0365. [ ] Validate visibility, overdraw and pop-in while driving past shrubs and hedges.
0366. [ ] Create licensed source and scale validation for rock faces and cliffs.
0367. [ ] Add collision, placement and clipping rules for rock faces and cliffs.
0368. [ ] Create instancing and distance-LOD variants for rock faces and cliffs.
0369. [ ] Add weathering, colour variation and material assignments for rock faces and cliffs.
0370. [ ] Validate visibility, overdraw and pop-in while driving past rock faces and cliffs.
0371. [ ] Create licensed source and scale validation for grandstands.
0372. [ ] Add collision, placement and clipping rules for grandstands.
0373. [ ] Create instancing and distance-LOD variants for grandstands.
0374. [ ] Add weathering, colour variation and material assignments for grandstands.
0375. [ ] Validate visibility, overdraw and pop-in while driving past grandstands.
0376. [ ] Create licensed source and scale validation for pit buildings.
0377. [ ] Add collision, placement and clipping rules for pit buildings.
0378. [ ] Create instancing and distance-LOD variants for pit buildings.
0379. [ ] Add weathering, colour variation and material assignments for pit buildings.
0380. [ ] Validate visibility, overdraw and pop-in while driving past pit buildings.
0381. [ ] Create licensed source and scale validation for pit-lane objects.
0382. [ ] Add collision, placement and clipping rules for pit-lane objects.
0383. [ ] Create instancing and distance-LOD variants for pit-lane objects.
0384. [ ] Add weathering, colour variation and material assignments for pit-lane objects.
0385. [ ] Validate visibility, overdraw and pop-in while driving past pit-lane objects.
0386. [ ] Create licensed source and scale validation for guardrails and barriers.
0387. [ ] Add collision, placement and clipping rules for guardrails and barriers.
0388. [ ] Create instancing and distance-LOD variants for guardrails and barriers.
0389. [ ] Add weathering, colour variation and material assignments for guardrails and barriers.
0390. [ ] Validate visibility, overdraw and pop-in while driving past guardrails and barriers.
0391. [ ] Create licensed source and scale validation for signs and advertising boards.
0392. [ ] Add collision, placement and clipping rules for signs and advertising boards.
0393. [ ] Create instancing and distance-LOD variants for signs and advertising boards.
0394. [ ] Add weathering, colour variation and material assignments for signs and advertising boards.
0395. [ ] Validate visibility, overdraw and pop-in while driving past signs and advertising boards.
0396. [ ] Create licensed source and scale validation for lighting poles and utility props.
0397. [ ] Add collision, placement and clipping rules for lighting poles and utility props.
0398. [ ] Create instancing and distance-LOD variants for lighting poles and utility props.
0399. [ ] Add weathering, colour variation and material assignments for lighting poles and utility props.
0400. [ ] Validate visibility, overdraw and pop-in while driving past lighting poles and utility props.

### 09. Weather and wet-world simulation

0401. [ ] Define bounded time-step behaviour and weather coupling for rain intensity state.
0402. [ ] Add deterministic simulation tests for rain intensity state.
0403. [ ] Connect visual state to physical state for rain intensity state.
0404. [ ] Test light, heavy and changing rain transitions for rain intensity state.
0405. [ ] Measure rendering and simulation cost under sustained rain for rain intensity state.
0406. [ ] Define bounded time-step behaviour and weather coupling for surface water accumulation.
0407. [ ] Add deterministic simulation tests for surface water accumulation.
0408. [ ] Connect visual state to physical state for surface water accumulation.
0409. [ ] Test light, heavy and changing rain transitions for surface water accumulation.
0410. [ ] Measure rendering and simulation cost under sustained rain for surface water accumulation.
0411. [ ] Define bounded time-step behaviour and weather coupling for puddle persistence.
0412. [ ] Add deterministic simulation tests for puddle persistence.
0413. [ ] Connect visual state to physical state for puddle persistence.
0414. [ ] Test light, heavy and changing rain transitions for puddle persistence.
0415. [ ] Measure rendering and simulation cost under sustained rain for puddle persistence.
0416. [ ] Define bounded time-step behaviour and weather coupling for track drainage.
0417. [ ] Add deterministic simulation tests for track drainage.
0418. [ ] Connect visual state to physical state for track drainage.
0419. [ ] Test light, heavy and changing rain transitions for track drainage.
0420. [ ] Measure rendering and simulation cost under sustained rain for track drainage.
0421. [ ] Define bounded time-step behaviour and weather coupling for tyre water evacuation.
0422. [ ] Add deterministic simulation tests for tyre water evacuation.
0423. [ ] Connect visual state to physical state for tyre water evacuation.
0424. [ ] Test light, heavy and changing rain transitions for tyre water evacuation.
0425. [ ] Measure rendering and simulation cost under sustained rain for tyre water evacuation.
0426. [ ] Define bounded time-step behaviour and weather coupling for tyre spray particles.
0427. [ ] Add deterministic simulation tests for tyre spray particles.
0428. [ ] Connect visual state to physical state for tyre spray particles.
0429. [ ] Test light, heavy and changing rain transitions for tyre spray particles.
0430. [ ] Measure rendering and simulation cost under sustained rain for tyre spray particles.
0431. [ ] Define bounded time-step behaviour and weather coupling for vehicle spray trails.
0432. [ ] Add deterministic simulation tests for vehicle spray trails.
0433. [ ] Connect visual state to physical state for vehicle spray trails.
0434. [ ] Test light, heavy and changing rain transitions for vehicle spray trails.
0435. [ ] Measure rendering and simulation cost under sustained rain for vehicle spray trails.
0436. [ ] Define bounded time-step behaviour and weather coupling for windshield droplet motion.
0437. [ ] Add deterministic simulation tests for windshield droplet motion.
0438. [ ] Connect visual state to physical state for windshield droplet motion.
0439. [ ] Test light, heavy and changing rain transitions for windshield droplet motion.
0440. [ ] Measure rendering and simulation cost under sustained rain for windshield droplet motion.
0441. [ ] Define bounded time-step behaviour and weather coupling for wiper-cleared glass regions.
0442. [ ] Add deterministic simulation tests for wiper-cleared glass regions.
0443. [ ] Connect visual state to physical state for wiper-cleared glass regions.
0444. [ ] Test light, heavy and changing rain transitions for wiper-cleared glass regions.
0445. [ ] Measure rendering and simulation cost under sustained rain for wiper-cleared glass regions.
0446. [ ] Define bounded time-step behaviour and weather coupling for fog and low-visibility transitions.
0447. [ ] Add deterministic simulation tests for fog and low-visibility transitions.
0448. [ ] Connect visual state to physical state for fog and low-visibility transitions.
0449. [ ] Test light, heavy and changing rain transitions for fog and low-visibility transitions.
0450. [ ] Measure rendering and simulation cost under sustained rain for fog and low-visibility transitions.

### 10. Tyres and contact-patch physics

0451. [ ] Document units, input ranges and calibrated parameters for longitudinal slip response.
0452. [ ] Add controlled telemetry scenarios for longitudinal slip response.
0453. [ ] Test new, warm, worn and wet tyre states for longitudinal slip response.
0454. [ ] Compare regression outputs against the baseline model for longitudinal slip response.
0455. [ ] Verify stable behaviour across frame rates and car configurations for longitudinal slip response.
0456. [ ] Document units, input ranges and calibrated parameters for lateral slip response.
0457. [ ] Add controlled telemetry scenarios for lateral slip response.
0458. [ ] Test new, warm, worn and wet tyre states for lateral slip response.
0459. [ ] Compare regression outputs against the baseline model for lateral slip response.
0460. [ ] Verify stable behaviour across frame rates and car configurations for lateral slip response.
0461. [ ] Document units, input ranges and calibrated parameters for combined-slip grip.
0462. [ ] Add controlled telemetry scenarios for combined-slip grip.
0463. [ ] Test new, warm, worn and wet tyre states for combined-slip grip.
0464. [ ] Compare regression outputs against the baseline model for combined-slip grip.
0465. [ ] Verify stable behaviour across frame rates and car configurations for combined-slip grip.
0466. [ ] Document units, input ranges and calibrated parameters for load-sensitive friction.
0467. [ ] Add controlled telemetry scenarios for load-sensitive friction.
0468. [ ] Test new, warm, worn and wet tyre states for load-sensitive friction.
0469. [ ] Compare regression outputs against the baseline model for load-sensitive friction.
0470. [ ] Verify stable behaviour across frame rates and car configurations for load-sensitive friction.
0471. [ ] Document units, input ranges and calibrated parameters for tyre pressure state.
0472. [ ] Add controlled telemetry scenarios for tyre pressure state.
0473. [ ] Test new, warm, worn and wet tyre states for tyre pressure state.
0474. [ ] Compare regression outputs against the baseline model for tyre pressure state.
0475. [ ] Verify stable behaviour across frame rates and car configurations for tyre pressure state.
0476. [ ] Document units, input ranges and calibrated parameters for tyre temperature state.
0477. [ ] Add controlled telemetry scenarios for tyre temperature state.
0478. [ ] Test new, warm, worn and wet tyre states for tyre temperature state.
0479. [ ] Compare regression outputs against the baseline model for tyre temperature state.
0480. [ ] Verify stable behaviour across frame rates and car configurations for tyre temperature state.
0481. [ ] Document units, input ranges and calibrated parameters for tread-depth and wear state.
0482. [ ] Add controlled telemetry scenarios for tread-depth and wear state.
0483. [ ] Test new, warm, worn and wet tyre states for tread-depth and wear state.
0484. [ ] Compare regression outputs against the baseline model for tread-depth and wear state.
0485. [ ] Verify stable behaviour across frame rates and car configurations for tread-depth and wear state.
0486. [ ] Document units, input ranges and calibrated parameters for wet-compound friction.
0487. [ ] Add controlled telemetry scenarios for wet-compound friction.
0488. [ ] Test new, warm, worn and wet tyre states for wet-compound friction.
0489. [ ] Compare regression outputs against the baseline model for wet-compound friction.
0490. [ ] Verify stable behaviour across frame rates and car configurations for wet-compound friction.
0491. [ ] Document units, input ranges and calibrated parameters for aquaplaning response.
0492. [ ] Add controlled telemetry scenarios for aquaplaning response.
0493. [ ] Test new, warm, worn and wet tyre states for aquaplaning response.
0494. [ ] Compare regression outputs against the baseline model for aquaplaning response.
0495. [ ] Verify stable behaviour across frame rates and car configurations for aquaplaning response.
0496. [ ] Document units, input ranges and calibrated parameters for surface-specific friction.
0497. [ ] Add controlled telemetry scenarios for surface-specific friction.
0498. [ ] Test new, warm, worn and wet tyre states for surface-specific friction.
0499. [ ] Compare regression outputs against the baseline model for surface-specific friction.
0500. [ ] Verify stable behaviour across frame rates and car configurations for surface-specific friction.

### 11. Suspension, chassis and steering

0501. [ ] Audit vehicle configuration inputs and safe limits for front suspension travel.
0502. [ ] Add parameter validation and fallback values for front suspension travel.
0503. [ ] Build telemetry plots and repeatable test manoeuvres for front suspension travel.
0504. [ ] Check interaction with tyre load and grip for front suspension travel.
0505. [ ] Run bump, kerb, braking and cornering regression tests for front suspension travel.
0506. [ ] Audit vehicle configuration inputs and safe limits for rear suspension travel.
0507. [ ] Add parameter validation and fallback values for rear suspension travel.
0508. [ ] Build telemetry plots and repeatable test manoeuvres for rear suspension travel.
0509. [ ] Check interaction with tyre load and grip for rear suspension travel.
0510. [ ] Run bump, kerb, braking and cornering regression tests for rear suspension travel.
0511. [ ] Audit vehicle configuration inputs and safe limits for spring rates.
0512. [ ] Add parameter validation and fallback values for spring rates.
0513. [ ] Build telemetry plots and repeatable test manoeuvres for spring rates.
0514. [ ] Check interaction with tyre load and grip for spring rates.
0515. [ ] Run bump, kerb, braking and cornering regression tests for spring rates.
0516. [ ] Audit vehicle configuration inputs and safe limits for damper compression.
0517. [ ] Add parameter validation and fallback values for damper compression.
0518. [ ] Build telemetry plots and repeatable test manoeuvres for damper compression.
0519. [ ] Check interaction with tyre load and grip for damper compression.
0520. [ ] Run bump, kerb, braking and cornering regression tests for damper compression.
0521. [ ] Audit vehicle configuration inputs and safe limits for damper rebound.
0522. [ ] Add parameter validation and fallback values for damper rebound.
0523. [ ] Build telemetry plots and repeatable test manoeuvres for damper rebound.
0524. [ ] Check interaction with tyre load and grip for damper rebound.
0525. [ ] Run bump, kerb, braking and cornering regression tests for damper rebound.
0526. [ ] Audit vehicle configuration inputs and safe limits for anti-roll bars.
0527. [ ] Add parameter validation and fallback values for anti-roll bars.
0528. [ ] Build telemetry plots and repeatable test manoeuvres for anti-roll bars.
0529. [ ] Check interaction with tyre load and grip for anti-roll bars.
0530. [ ] Run bump, kerb, braking and cornering regression tests for anti-roll bars.
0531. [ ] Audit vehicle configuration inputs and safe limits for steering ratio.
0532. [ ] Add parameter validation and fallback values for steering ratio.
0533. [ ] Build telemetry plots and repeatable test manoeuvres for steering ratio.
0534. [ ] Check interaction with tyre load and grip for steering ratio.
0535. [ ] Run bump, kerb, braking and cornering regression tests for steering ratio.
0536. [ ] Audit vehicle configuration inputs and safe limits for toe and camber.
0537. [ ] Add parameter validation and fallback values for toe and camber.
0538. [ ] Build telemetry plots and repeatable test manoeuvres for toe and camber.
0539. [ ] Check interaction with tyre load and grip for toe and camber.
0540. [ ] Run bump, kerb, braking and cornering regression tests for toe and camber.
0541. [ ] Audit vehicle configuration inputs and safe limits for chassis load transfer.
0542. [ ] Add parameter validation and fallback values for chassis load transfer.
0543. [ ] Build telemetry plots and repeatable test manoeuvres for chassis load transfer.
0544. [ ] Check interaction with tyre load and grip for chassis load transfer.
0545. [ ] Run bump, kerb, braking and cornering regression tests for chassis load transfer.
0546. [ ] Audit vehicle configuration inputs and safe limits for wheel alignment and pivots.
0547. [ ] Add parameter validation and fallback values for wheel alignment and pivots.
0548. [ ] Build telemetry plots and repeatable test manoeuvres for wheel alignment and pivots.
0549. [ ] Check interaction with tyre load and grip for wheel alignment and pivots.
0550. [ ] Run bump, kerb, braking and cornering regression tests for wheel alignment and pivots.

### 12. Powertrain, drivetrain and aerodynamics

0551. [ ] Validate units and source vehicle parameters for engine torque curve.
0552. [ ] Add deterministic low-speed and high-load tests for engine torque curve.
0553. [ ] Check thermal, torque and limit handling for engine torque curve.
0554. [ ] Compare telemetry against expected reference curves for engine torque curve.
0555. [ ] Check interactions with wet grip and vehicle stability for engine torque curve.
0556. [ ] Validate units and source vehicle parameters for engine braking.
0557. [ ] Add deterministic low-speed and high-load tests for engine braking.
0558. [ ] Check thermal, torque and limit handling for engine braking.
0559. [ ] Compare telemetry against expected reference curves for engine braking.
0560. [ ] Check interactions with wet grip and vehicle stability for engine braking.
0561. [ ] Validate units and source vehicle parameters for gear ratios.
0562. [ ] Add deterministic low-speed and high-load tests for gear ratios.
0563. [ ] Check thermal, torque and limit handling for gear ratios.
0564. [ ] Compare telemetry against expected reference curves for gear ratios.
0565. [ ] Check interactions with wet grip and vehicle stability for gear ratios.
0566. [ ] Validate units and source vehicle parameters for clutch engagement.
0567. [ ] Add deterministic low-speed and high-load tests for clutch engagement.
0568. [ ] Check thermal, torque and limit handling for clutch engagement.
0569. [ ] Compare telemetry against expected reference curves for clutch engagement.
0570. [ ] Check interactions with wet grip and vehicle stability for clutch engagement.
0571. [ ] Validate units and source vehicle parameters for gearshift timing.
0572. [ ] Add deterministic low-speed and high-load tests for gearshift timing.
0573. [ ] Check thermal, torque and limit handling for gearshift timing.
0574. [ ] Compare telemetry against expected reference curves for gearshift timing.
0575. [ ] Check interactions with wet grip and vehicle stability for gearshift timing.
0576. [ ] Validate units and source vehicle parameters for limited-slip differential.
0577. [ ] Add deterministic low-speed and high-load tests for limited-slip differential.
0578. [ ] Check thermal, torque and limit handling for limited-slip differential.
0579. [ ] Compare telemetry against expected reference curves for limited-slip differential.
0580. [ ] Check interactions with wet grip and vehicle stability for limited-slip differential.
0581. [ ] Validate units and source vehicle parameters for traction-control response.
0582. [ ] Add deterministic low-speed and high-load tests for traction-control response.
0583. [ ] Check thermal, torque and limit handling for traction-control response.
0584. [ ] Compare telemetry against expected reference curves for traction-control response.
0585. [ ] Check interactions with wet grip and vehicle stability for traction-control response.
0586. [ ] Validate units and source vehicle parameters for brake balance.
0587. [ ] Add deterministic low-speed and high-load tests for brake balance.
0588. [ ] Check thermal, torque and limit handling for brake balance.
0589. [ ] Compare telemetry against expected reference curves for brake balance.
0590. [ ] Check interactions with wet grip and vehicle stability for brake balance.
0591. [ ] Validate units and source vehicle parameters for front aerodynamic load.
0592. [ ] Add deterministic low-speed and high-load tests for front aerodynamic load.
0593. [ ] Check thermal, torque and limit handling for front aerodynamic load.
0594. [ ] Compare telemetry against expected reference curves for front aerodynamic load.
0595. [ ] Check interactions with wet grip and vehicle stability for front aerodynamic load.
0596. [ ] Validate units and source vehicle parameters for rear aerodynamic load.
0597. [ ] Add deterministic low-speed and high-load tests for rear aerodynamic load.
0598. [ ] Check thermal, torque and limit handling for rear aerodynamic load.
0599. [ ] Compare telemetry against expected reference curves for rear aerodynamic load.
0600. [ ] Check interactions with wet grip and vehicle stability for rear aerodynamic load.

### 13. Collision, damage and vehicle durability

0601. [ ] Define per-model authoring requirements and safe bounds for vehicle collision bounds.
0602. [ ] Add repeatable collision regression scenarios for vehicle collision bounds.
0603. [ ] Validate physics state and visual state stay synchronized for vehicle collision bounds.
0604. [ ] Add save, reload and repair tests for vehicle collision bounds.
0605. [ ] Document features that remain unsupported by the current engine for vehicle collision bounds.
0606. [ ] Define per-model authoring requirements and safe bounds for wheel impact response.
0607. [ ] Add repeatable collision regression scenarios for wheel impact response.
0608. [ ] Validate physics state and visual state stay synchronized for wheel impact response.
0609. [ ] Add save, reload and repair tests for wheel impact response.
0610. [ ] Document features that remain unsupported by the current engine for wheel impact response.
0611. [ ] Define per-model authoring requirements and safe bounds for suspension damage zones.
0612. [ ] Add repeatable collision regression scenarios for suspension damage zones.
0613. [ ] Validate physics state and visual state stay synchronized for suspension damage zones.
0614. [ ] Add save, reload and repair tests for suspension damage zones.
0615. [ ] Document features that remain unsupported by the current engine for suspension damage zones.
0616. [ ] Define per-model authoring requirements and safe bounds for bumper damage zones.
0617. [ ] Add repeatable collision regression scenarios for bumper damage zones.
0618. [ ] Validate physics state and visual state stay synchronized for bumper damage zones.
0619. [ ] Add save, reload and repair tests for bumper damage zones.
0620. [ ] Document features that remain unsupported by the current engine for bumper damage zones.
0621. [ ] Define per-model authoring requirements and safe bounds for door and panel damage states.
0622. [ ] Add repeatable collision regression scenarios for door and panel damage states.
0623. [ ] Validate physics state and visual state stay synchronized for door and panel damage states.
0624. [ ] Add save, reload and repair tests for door and panel damage states.
0625. [ ] Document features that remain unsupported by the current engine for door and panel damage states.
0626. [ ] Define per-model authoring requirements and safe bounds for glass damage visuals.
0627. [ ] Add repeatable collision regression scenarios for glass damage visuals.
0628. [ ] Validate physics state and visual state stay synchronized for glass damage visuals.
0629. [ ] Add save, reload and repair tests for glass damage visuals.
0630. [ ] Document features that remain unsupported by the current engine for glass damage visuals.
0631. [ ] Define per-model authoring requirements and safe bounds for wheel and tyre damage.
0632. [ ] Add repeatable collision regression scenarios for wheel and tyre damage.
0633. [ ] Validate physics state and visual state stay synchronized for wheel and tyre damage.
0634. [ ] Add save, reload and repair tests for wheel and tyre damage.
0635. [ ] Document features that remain unsupported by the current engine for wheel and tyre damage.
0636. [ ] Define per-model authoring requirements and safe bounds for detachable cosmetic parts.
0637. [ ] Add repeatable collision regression scenarios for detachable cosmetic parts.
0638. [ ] Validate physics state and visual state stay synchronized for detachable cosmetic parts.
0639. [ ] Add save, reload and repair tests for detachable cosmetic parts.
0640. [ ] Document features that remain unsupported by the current engine for detachable cosmetic parts.
0641. [ ] Define per-model authoring requirements and safe bounds for damage persistence.
0642. [ ] Add repeatable collision regression scenarios for damage persistence.
0643. [ ] Validate physics state and visual state stay synchronized for damage persistence.
0644. [ ] Add save, reload and repair tests for damage persistence.
0645. [ ] Document features that remain unsupported by the current engine for damage persistence.
0646. [ ] Define per-model authoring requirements and safe bounds for repair and reset workflow.
0647. [ ] Add repeatable collision regression scenarios for repair and reset workflow.
0648. [ ] Validate physics state and visual state stay synchronized for repair and reset workflow.
0649. [ ] Add save, reload and repair tests for repair and reset workflow.
0650. [ ] Document features that remain unsupported by the current engine for repair and reset workflow.

### 14. AI drivers and road behaviour

0651. [ ] Define deterministic input and output telemetry for racing-line planning.
0652. [ ] Add scripted scenarios with clear expected outcomes for racing-line planning.
0653. [ ] Validate behaviour on multiple track layouts for racing-line planning.
0654. [ ] Measure CPU cost as opponent count increases for racing-line planning.
0655. [ ] Add regression checks for unsafe or unstable behaviour in racing-line planning.
0656. [ ] Define deterministic input and output telemetry for corner entry decisions.
0657. [ ] Add scripted scenarios with clear expected outcomes for corner entry decisions.
0658. [ ] Validate behaviour on multiple track layouts for corner entry decisions.
0659. [ ] Measure CPU cost as opponent count increases for corner entry decisions.
0660. [ ] Add regression checks for unsafe or unstable behaviour in corner entry decisions.
0661. [ ] Define deterministic input and output telemetry for braking-point adaptation.
0662. [ ] Add scripted scenarios with clear expected outcomes for braking-point adaptation.
0663. [ ] Validate behaviour on multiple track layouts for braking-point adaptation.
0664. [ ] Measure CPU cost as opponent count increases for braking-point adaptation.
0665. [ ] Add regression checks for unsafe or unstable behaviour in braking-point adaptation.
0666. [ ] Define deterministic input and output telemetry for wet-weather pace.
0667. [ ] Add scripted scenarios with clear expected outcomes for wet-weather pace.
0668. [ ] Validate behaviour on multiple track layouts for wet-weather pace.
0669. [ ] Measure CPU cost as opponent count increases for wet-weather pace.
0670. [ ] Add regression checks for unsafe or unstable behaviour in wet-weather pace.
0671. [ ] Define deterministic input and output telemetry for overtaking decisions.
0672. [ ] Add scripted scenarios with clear expected outcomes for overtaking decisions.
0673. [ ] Validate behaviour on multiple track layouts for overtaking decisions.
0674. [ ] Measure CPU cost as opponent count increases for overtaking decisions.
0675. [ ] Add regression checks for unsafe or unstable behaviour in overtaking decisions.
0676. [ ] Define deterministic input and output telemetry for defensive driving.
0677. [ ] Add scripted scenarios with clear expected outcomes for defensive driving.
0678. [ ] Validate behaviour on multiple track layouts for defensive driving.
0679. [ ] Measure CPU cost as opponent count increases for defensive driving.
0680. [ ] Add regression checks for unsafe or unstable behaviour in defensive driving.
0681. [ ] Define deterministic input and output telemetry for traffic lane selection.
0682. [ ] Add scripted scenarios with clear expected outcomes for traffic lane selection.
0683. [ ] Validate behaviour on multiple track layouts for traffic lane selection.
0684. [ ] Measure CPU cost as opponent count increases for traffic lane selection.
0685. [ ] Add regression checks for unsafe or unstable behaviour in traffic lane selection.
0686. [ ] Define deterministic input and output telemetry for opponent awareness.
0687. [ ] Add scripted scenarios with clear expected outcomes for opponent awareness.
0688. [ ] Validate behaviour on multiple track layouts for opponent awareness.
0689. [ ] Measure CPU cost as opponent count increases for opponent awareness.
0690. [ ] Add regression checks for unsafe or unstable behaviour in opponent awareness.
0691. [ ] Define deterministic input and output telemetry for pit-entry behaviour.
0692. [ ] Add scripted scenarios with clear expected outcomes for pit-entry behaviour.
0693. [ ] Validate behaviour on multiple track layouts for pit-entry behaviour.
0694. [ ] Measure CPU cost as opponent count increases for pit-entry behaviour.
0695. [ ] Add regression checks for unsafe or unstable behaviour in pit-entry behaviour.
0696. [ ] Define deterministic input and output telemetry for recovery after mistakes.
0697. [ ] Add scripted scenarios with clear expected outcomes for recovery after mistakes.
0698. [ ] Validate behaviour on multiple track layouts for recovery after mistakes.
0699. [ ] Measure CPU cost as opponent count increases for recovery after mistakes.
0700. [ ] Add regression checks for unsafe or unstable behaviour in recovery after mistakes.

### 15. Race modes and event systems

0701. [ ] Specify user flow, rules and save data for quick race setup.
0702. [ ] Add valid, invalid and interrupted-session tests for quick race setup.
0703. [ ] Connect event setup to cars, tracks and weather for quick race setup.
0704. [ ] Validate controller, touch and gamepad navigation for quick race setup.
0705. [ ] Add telemetry and reproducible event regression fixtures for quick race setup.
0706. [ ] Specify user flow, rules and save data for championship progression.
0707. [ ] Add valid, invalid and interrupted-session tests for championship progression.
0708. [ ] Connect event setup to cars, tracks and weather for championship progression.
0709. [ ] Validate controller, touch and gamepad navigation for championship progression.
0710. [ ] Add telemetry and reproducible event regression fixtures for championship progression.
0711. [ ] Specify user flow, rules and save data for time trial rules.
0712. [ ] Add valid, invalid and interrupted-session tests for time trial rules.
0713. [ ] Connect event setup to cars, tracks and weather for time trial rules.
0714. [ ] Validate controller, touch and gamepad navigation for time trial rules.
0715. [ ] Add telemetry and reproducible event regression fixtures for time trial rules.
0716. [ ] Specify user flow, rules and save data for checkpoint events.
0717. [ ] Add valid, invalid and interrupted-session tests for checkpoint events.
0718. [ ] Connect event setup to cars, tracks and weather for checkpoint events.
0719. [ ] Validate controller, touch and gamepad navigation for checkpoint events.
0720. [ ] Add telemetry and reproducible event regression fixtures for checkpoint events.
0721. [ ] Specify user flow, rules and save data for point-to-point events.
0722. [ ] Add valid, invalid and interrupted-session tests for point-to-point events.
0723. [ ] Connect event setup to cars, tracks and weather for point-to-point events.
0724. [ ] Validate controller, touch and gamepad navigation for point-to-point events.
0725. [ ] Add telemetry and reproducible event regression fixtures for point-to-point events.
0726. [ ] Specify user flow, rules and save data for traffic challenge events.
0727. [ ] Add valid, invalid and interrupted-session tests for traffic challenge events.
0728. [ ] Connect event setup to cars, tracks and weather for traffic challenge events.
0729. [ ] Validate controller, touch and gamepad navigation for traffic challenge events.
0730. [ ] Add telemetry and reproducible event regression fixtures for traffic challenge events.
0731. [ ] Specify user flow, rules and save data for weather-based events.
0732. [ ] Add valid, invalid and interrupted-session tests for weather-based events.
0733. [ ] Connect event setup to cars, tracks and weather for weather-based events.
0734. [ ] Validate controller, touch and gamepad navigation for weather-based events.
0735. [ ] Add telemetry and reproducible event regression fixtures for weather-based events.
0736. [ ] Specify user flow, rules and save data for vehicle class restrictions.
0737. [ ] Add valid, invalid and interrupted-session tests for vehicle class restrictions.
0738. [ ] Connect event setup to cars, tracks and weather for vehicle class restrictions.
0739. [ ] Validate controller, touch and gamepad navigation for vehicle class restrictions.
0740. [ ] Add telemetry and reproducible event regression fixtures for vehicle class restrictions.
0741. [ ] Specify user flow, rules and save data for race restart and recovery.
0742. [ ] Add valid, invalid and interrupted-session tests for race restart and recovery.
0743. [ ] Connect event setup to cars, tracks and weather for race restart and recovery.
0744. [ ] Validate controller, touch and gamepad navigation for race restart and recovery.
0745. [ ] Add telemetry and reproducible event regression fixtures for race restart and recovery.
0746. [ ] Specify user flow, rules and save data for results and replay records.
0747. [ ] Add valid, invalid and interrupted-session tests for results and replay records.
0748. [ ] Connect event setup to cars, tracks and weather for results and replay records.
0749. [ ] Validate controller, touch and gamepad navigation for results and replay records.
0750. [ ] Add telemetry and reproducible event regression fixtures for results and replay records.

### 16. Garage, menus, HUD and interface

0751. [ ] Define layout hierarchy and readable type scales for garage vehicle browser.
0752. [ ] Add loading, empty, error and disabled states for garage vehicle browser.
0753. [ ] Validate touch targets, focus order and gamepad use for garage vehicle browser.
0754. [ ] Add localization and small-screen layout checks for garage vehicle browser.
0755. [ ] Add UI automation and screenshot regression coverage for garage vehicle browser.
0756. [ ] Define layout hierarchy and readable type scales for car detail viewer.
0757. [ ] Add loading, empty, error and disabled states for car detail viewer.
0758. [ ] Validate touch targets, focus order and gamepad use for car detail viewer.
0759. [ ] Add localization and small-screen layout checks for car detail viewer.
0760. [ ] Add UI automation and screenshot regression coverage for car detail viewer.
0761. [ ] Define layout hierarchy and readable type scales for paint and livery selection.
0762. [ ] Add loading, empty, error and disabled states for paint and livery selection.
0763. [ ] Validate touch targets, focus order and gamepad use for paint and livery selection.
0764. [ ] Add localization and small-screen layout checks for paint and livery selection.
0765. [ ] Add UI automation and screenshot regression coverage for paint and livery selection.
0766. [ ] Define layout hierarchy and readable type scales for track selection screen.
0767. [ ] Add loading, empty, error and disabled states for track selection screen.
0768. [ ] Validate touch targets, focus order and gamepad use for track selection screen.
0769. [ ] Add localization and small-screen layout checks for track selection screen.
0770. [ ] Add UI automation and screenshot regression coverage for track selection screen.
0771. [ ] Define layout hierarchy and readable type scales for race setup screen.
0772. [ ] Add loading, empty, error and disabled states for race setup screen.
0773. [ ] Validate touch targets, focus order and gamepad use for race setup screen.
0774. [ ] Add localization and small-screen layout checks for race setup screen.
0775. [ ] Add UI automation and screenshot regression coverage for race setup screen.
0776. [ ] Define layout hierarchy and readable type scales for graphics settings panel.
0777. [ ] Add loading, empty, error and disabled states for graphics settings panel.
0778. [ ] Validate touch targets, focus order and gamepad use for graphics settings panel.
0779. [ ] Add localization and small-screen layout checks for graphics settings panel.
0780. [ ] Add UI automation and screenshot regression coverage for graphics settings panel.
0781. [ ] Define layout hierarchy and readable type scales for weather selection panel.
0782. [ ] Add loading, empty, error and disabled states for weather selection panel.
0783. [ ] Validate touch targets, focus order and gamepad use for weather selection panel.
0784. [ ] Add localization and small-screen layout checks for weather selection panel.
0785. [ ] Add UI automation and screenshot regression coverage for weather selection panel.
0786. [ ] Define layout hierarchy and readable type scales for in-race speed and gear HUD.
0787. [ ] Add loading, empty, error and disabled states for in-race speed and gear HUD.
0788. [ ] Validate touch targets, focus order and gamepad use for in-race speed and gear HUD.
0789. [ ] Add localization and small-screen layout checks for in-race speed and gear HUD.
0790. [ ] Add UI automation and screenshot regression coverage for in-race speed and gear HUD.
0791. [ ] Define layout hierarchy and readable type scales for minimap and route display.
0792. [ ] Add loading, empty, error and disabled states for minimap and route display.
0793. [ ] Validate touch targets, focus order and gamepad use for minimap and route display.
0794. [ ] Add localization and small-screen layout checks for minimap and route display.
0795. [ ] Add UI automation and screenshot regression coverage for minimap and route display.
0796. [ ] Define layout hierarchy and readable type scales for pause and results screens.
0797. [ ] Add loading, empty, error and disabled states for pause and results screens.
0798. [ ] Validate touch targets, focus order and gamepad use for pause and results screens.
0799. [ ] Add localization and small-screen layout checks for pause and results screens.
0800. [ ] Add UI automation and screenshot regression coverage for pause and results screens.

### 17. Controls, accessibility and driver assists

0801. [ ] Define default values and safe calibration for touch steering wheel.
0802. [ ] Add dead-zone, scaling and edge-case tests for touch steering wheel.
0803. [ ] Validate simultaneous touch and controller input for touch steering wheel.
0804. [ ] Add persistence and profile-switch tests for touch steering wheel.
0805. [ ] Measure input latency and frame pacing for touch steering wheel.
0806. [ ] Define default values and safe calibration for tilt steering input.
0807. [ ] Add dead-zone, scaling and edge-case tests for tilt steering input.
0808. [ ] Validate simultaneous touch and controller input for tilt steering input.
0809. [ ] Add persistence and profile-switch tests for tilt steering input.
0810. [ ] Measure input latency and frame pacing for tilt steering input.
0811. [ ] Define default values and safe calibration for on-screen steering buttons.
0812. [ ] Add dead-zone, scaling and edge-case tests for on-screen steering buttons.
0813. [ ] Validate simultaneous touch and controller input for on-screen steering buttons.
0814. [ ] Add persistence and profile-switch tests for on-screen steering buttons.
0815. [ ] Measure input latency and frame pacing for on-screen steering buttons.
0816. [ ] Define default values and safe calibration for throttle and brake controls.
0817. [ ] Add dead-zone, scaling and edge-case tests for throttle and brake controls.
0818. [ ] Validate simultaneous touch and controller input for throttle and brake controls.
0819. [ ] Add persistence and profile-switch tests for throttle and brake controls.
0820. [ ] Measure input latency and frame pacing for throttle and brake controls.
0821. [ ] Define default values and safe calibration for handbrake control.
0822. [ ] Add dead-zone, scaling and edge-case tests for handbrake control.
0823. [ ] Validate simultaneous touch and controller input for handbrake control.
0824. [ ] Add persistence and profile-switch tests for handbrake control.
0825. [ ] Measure input latency and frame pacing for handbrake control.
0826. [ ] Define default values and safe calibration for manual gear shifting.
0827. [ ] Add dead-zone, scaling and edge-case tests for manual gear shifting.
0828. [ ] Validate simultaneous touch and controller input for manual gear shifting.
0829. [ ] Add persistence and profile-switch tests for manual gear shifting.
0830. [ ] Measure input latency and frame pacing for manual gear shifting.
0831. [ ] Define default values and safe calibration for gamepad mappings.
0832. [ ] Add dead-zone, scaling and edge-case tests for gamepad mappings.
0833. [ ] Validate simultaneous touch and controller input for gamepad mappings.
0834. [ ] Add persistence and profile-switch tests for gamepad mappings.
0835. [ ] Measure input latency and frame pacing for gamepad mappings.
0836. [ ] Define default values and safe calibration for steering sensitivity.
0837. [ ] Add dead-zone, scaling and edge-case tests for steering sensitivity.
0838. [ ] Validate simultaneous touch and controller input for steering sensitivity.
0839. [ ] Add persistence and profile-switch tests for steering sensitivity.
0840. [ ] Measure input latency and frame pacing for steering sensitivity.
0841. [ ] Define default values and safe calibration for driving assists.
0842. [ ] Add dead-zone, scaling and edge-case tests for driving assists.
0843. [ ] Validate simultaneous touch and controller input for driving assists.
0844. [ ] Add persistence and profile-switch tests for driving assists.
0845. [ ] Measure input latency and frame pacing for driving assists.
0846. [ ] Define default values and safe calibration for remappable accessibility controls.
0847. [ ] Add dead-zone, scaling and edge-case tests for remappable accessibility controls.
0848. [ ] Validate simultaneous touch and controller input for remappable accessibility controls.
0849. [ ] Add persistence and profile-switch tests for remappable accessibility controls.
0850. [ ] Measure input latency and frame pacing for remappable accessibility controls.

### 18. Audio and environmental sound

0851. [ ] Record or source assets with clear license provenance for engine idle and load layers.
0852. [ ] Define distance, pitch and volume curves for engine idle and load layers.
0853. [ ] Add mixing priority and voice-limit rules for engine idle and load layers.
0854. [ ] Validate stereo, mono and device audio focus behaviour for engine idle and load layers.
0855. [ ] Profile memory and CPU cost during crowded scenes with engine idle and load layers.
0856. [ ] Record or source assets with clear license provenance for gearshift and clutch sounds.
0857. [ ] Define distance, pitch and volume curves for gearshift and clutch sounds.
0858. [ ] Add mixing priority and voice-limit rules for gearshift and clutch sounds.
0859. [ ] Validate stereo, mono and device audio focus behaviour for gearshift and clutch sounds.
0860. [ ] Profile memory and CPU cost during crowded scenes with gearshift and clutch sounds.
0861. [ ] Record or source assets with clear license provenance for exhaust and turbo sounds.
0862. [ ] Define distance, pitch and volume curves for exhaust and turbo sounds.
0863. [ ] Add mixing priority and voice-limit rules for exhaust and turbo sounds.
0864. [ ] Validate stereo, mono and device audio focus behaviour for exhaust and turbo sounds.
0865. [ ] Profile memory and CPU cost during crowded scenes with exhaust and turbo sounds.
0866. [ ] Record or source assets with clear license provenance for tyre scrub and squeal.
0867. [ ] Define distance, pitch and volume curves for tyre scrub and squeal.
0868. [ ] Add mixing priority and voice-limit rules for tyre scrub and squeal.
0869. [ ] Validate stereo, mono and device audio focus behaviour for tyre scrub and squeal.
0870. [ ] Profile memory and CPU cost during crowded scenes with tyre scrub and squeal.
0871. [ ] Record or source assets with clear license provenance for wet-road tyre noise.
0872. [ ] Define distance, pitch and volume curves for wet-road tyre noise.
0873. [ ] Add mixing priority and voice-limit rules for wet-road tyre noise.
0874. [ ] Validate stereo, mono and device audio focus behaviour for wet-road tyre noise.
0875. [ ] Profile memory and CPU cost during crowded scenes with wet-road tyre noise.
0876. [ ] Record or source assets with clear license provenance for rain on vehicle glass.
0877. [ ] Define distance, pitch and volume curves for rain on vehicle glass.
0878. [ ] Add mixing priority and voice-limit rules for rain on vehicle glass.
0879. [ ] Validate stereo, mono and device audio focus behaviour for rain on vehicle glass.
0880. [ ] Profile memory and CPU cost during crowded scenes with rain on vehicle glass.
0881. [ ] Record or source assets with clear license provenance for rain on track surfaces.
0882. [ ] Define distance, pitch and volume curves for rain on track surfaces.
0883. [ ] Add mixing priority and voice-limit rules for rain on track surfaces.
0884. [ ] Validate stereo, mono and device audio focus behaviour for rain on track surfaces.
0885. [ ] Profile memory and CPU cost during crowded scenes with rain on track surfaces.
0886. [ ] Record or source assets with clear license provenance for wind and passing air.
0887. [ ] Define distance, pitch and volume curves for wind and passing air.
0888. [ ] Add mixing priority and voice-limit rules for wind and passing air.
0889. [ ] Validate stereo, mono and device audio focus behaviour for wind and passing air.
0890. [ ] Profile memory and CPU cost during crowded scenes with wind and passing air.
0891. [ ] Record or source assets with clear license provenance for barrier and surface impacts.
0892. [ ] Define distance, pitch and volume curves for barrier and surface impacts.
0893. [ ] Add mixing priority and voice-limit rules for barrier and surface impacts.
0894. [ ] Validate stereo, mono and device audio focus behaviour for barrier and surface impacts.
0895. [ ] Profile memory and CPU cost during crowded scenes with barrier and surface impacts.
0896. [ ] Record or source assets with clear license provenance for crowd and track ambience.
0897. [ ] Define distance, pitch and volume curves for crowd and track ambience.
0898. [ ] Add mixing priority and voice-limit rules for crowd and track ambience.
0899. [ ] Validate stereo, mono and device audio focus behaviour for crowd and track ambience.
0900. [ ] Profile memory and CPU cost during crowded scenes with crowd and track ambience.

### 19. Android performance and resource management

0901. [ ] Capture baseline timing and memory measurements for render-thread scheduling.
0902. [ ] Add bounded queues and explicit ownership for render-thread scheduling.
0903. [ ] Add failure-path and low-memory recovery tests for render-thread scheduling.
0904. [ ] Profile on Mali hardware without reducing visible quality of render-thread scheduling.
0905. [ ] Document performance budgets and CI acceptance thresholds for render-thread scheduling.
0906. [ ] Capture baseline timing and memory measurements for simulation-thread scheduling.
0907. [ ] Add bounded queues and explicit ownership for simulation-thread scheduling.
0908. [ ] Add failure-path and low-memory recovery tests for simulation-thread scheduling.
0909. [ ] Profile on Mali hardware without reducing visible quality of simulation-thread scheduling.
0910. [ ] Document performance budgets and CI acceptance thresholds for simulation-thread scheduling.
0911. [ ] Capture baseline timing and memory measurements for texture residency.
0912. [ ] Add bounded queues and explicit ownership for texture residency.
0913. [ ] Add failure-path and low-memory recovery tests for texture residency.
0914. [ ] Profile on Mali hardware without reducing visible quality of texture residency.
0915. [ ] Document performance budgets and CI acceptance thresholds for texture residency.
0916. [ ] Capture baseline timing and memory measurements for mesh and LOD residency.
0917. [ ] Add bounded queues and explicit ownership for mesh and LOD residency.
0918. [ ] Add failure-path and low-memory recovery tests for mesh and LOD residency.
0919. [ ] Profile on Mali hardware without reducing visible quality of mesh and LOD residency.
0920. [ ] Document performance budgets and CI acceptance thresholds for mesh and LOD residency.
0921. [ ] Capture baseline timing and memory measurements for shader program cache.
0922. [ ] Add bounded queues and explicit ownership for shader program cache.
0923. [ ] Add failure-path and low-memory recovery tests for shader program cache.
0924. [ ] Profile on Mali hardware without reducing visible quality of shader program cache.
0925. [ ] Document performance budgets and CI acceptance thresholds for shader program cache.
0926. [ ] Capture baseline timing and memory measurements for asset decode pipeline.
0927. [ ] Add bounded queues and explicit ownership for asset decode pipeline.
0928. [ ] Add failure-path and low-memory recovery tests for asset decode pipeline.
0929. [ ] Profile on Mali hardware without reducing visible quality of asset decode pipeline.
0930. [ ] Document performance budgets and CI acceptance thresholds for asset decode pipeline.
0931. [ ] Capture baseline timing and memory measurements for APK asset staging.
0932. [ ] Add bounded queues and explicit ownership for APK asset staging.
0933. [ ] Add failure-path and low-memory recovery tests for APK asset staging.
0934. [ ] Profile on Mali hardware without reducing visible quality of APK asset staging.
0935. [ ] Document performance budgets and CI acceptance thresholds for APK asset staging.
0936. [ ] Capture baseline timing and memory measurements for native library loading.
0937. [ ] Add bounded queues and explicit ownership for native library loading.
0938. [ ] Add failure-path and low-memory recovery tests for native library loading.
0939. [ ] Profile on Mali hardware without reducing visible quality of native library loading.
0940. [ ] Document performance budgets and CI acceptance thresholds for native library loading.
0941. [ ] Capture baseline timing and memory measurements for background and resume lifecycle.
0942. [ ] Add bounded queues and explicit ownership for background and resume lifecycle.
0943. [ ] Add failure-path and low-memory recovery tests for background and resume lifecycle.
0944. [ ] Profile on Mali hardware without reducing visible quality of background and resume lifecycle.
0945. [ ] Document performance budgets and CI acceptance thresholds for background and resume lifecycle.
0946. [ ] Capture baseline timing and memory measurements for thermal and sustained-load behaviour.
0947. [ ] Add bounded queues and explicit ownership for thermal and sustained-load behaviour.
0948. [ ] Add failure-path and low-memory recovery tests for thermal and sustained-load behaviour.
0949. [ ] Profile on Mali hardware without reducing visible quality of thermal and sustained-load behaviour.
0950. [ ] Document performance budgets and CI acceptance thresholds for thermal and sustained-load behaviour.

### 20. Stability, testing and release quality

0951. [ ] Add reproducible unit or integration tests for weather math tests.
0952. [ ] Add malformed-input and boundary-value coverage for weather math tests.
0953. [ ] Publish failure diagnostics with build and device context for weather math tests.
0954. [ ] Add clean-build and repeat-build validation for weather math tests.
0955. [ ] Require evidence and explicit pass status before marking weather math tests complete.
0956. [ ] Add reproducible unit or integration tests for tyre model tests.
0957. [ ] Add malformed-input and boundary-value coverage for tyre model tests.
0958. [ ] Publish failure diagnostics with build and device context for tyre model tests.
0959. [ ] Add clean-build and repeat-build validation for tyre model tests.
0960. [ ] Require evidence and explicit pass status before marking tyre model tests complete.
0961. [ ] Add reproducible unit or integration tests for vehicle asset validation.
0962. [ ] Add malformed-input and boundary-value coverage for vehicle asset validation.
0963. [ ] Publish failure diagnostics with build and device context for vehicle asset validation.
0964. [ ] Add clean-build and repeat-build validation for vehicle asset validation.
0965. [ ] Require evidence and explicit pass status before marking vehicle asset validation complete.
0966. [ ] Add reproducible unit or integration tests for track asset validation.
0967. [ ] Add malformed-input and boundary-value coverage for track asset validation.
0968. [ ] Publish failure diagnostics with build and device context for track asset validation.
0969. [ ] Add clean-build and repeat-build validation for track asset validation.
0970. [ ] Require evidence and explicit pass status before marking track asset validation complete.
0971. [ ] Add reproducible unit or integration tests for shader compile checks.
0972. [ ] Add malformed-input and boundary-value coverage for shader compile checks.
0973. [ ] Publish failure diagnostics with build and device context for shader compile checks.
0974. [ ] Add clean-build and repeat-build validation for shader compile checks.
0975. [ ] Require evidence and explicit pass status before marking shader compile checks complete.
0976. [ ] Add reproducible unit or integration tests for renderer state restoration.
0977. [ ] Add malformed-input and boundary-value coverage for renderer state restoration.
0978. [ ] Publish failure diagnostics with build and device context for renderer state restoration.
0979. [ ] Add clean-build and repeat-build validation for renderer state restoration.
0980. [ ] Require evidence and explicit pass status before marking renderer state restoration complete.
0981. [ ] Add reproducible unit or integration tests for save and profile migration.
0982. [ ] Add malformed-input and boundary-value coverage for save and profile migration.
0983. [ ] Publish failure diagnostics with build and device context for save and profile migration.
0984. [ ] Add clean-build and repeat-build validation for save and profile migration.
0985. [ ] Require evidence and explicit pass status before marking save and profile migration complete.
0986. [ ] Add reproducible unit or integration tests for activity lifecycle transitions.
0987. [ ] Add malformed-input and boundary-value coverage for activity lifecycle transitions.
0988. [ ] Publish failure diagnostics with build and device context for activity lifecycle transitions.
0989. [ ] Add clean-build and repeat-build validation for activity lifecycle transitions.
0990. [ ] Require evidence and explicit pass status before marking activity lifecycle transitions complete.
0991. [ ] Add reproducible unit or integration tests for native crash symbolication.
0992. [ ] Add malformed-input and boundary-value coverage for native crash symbolication.
0993. [ ] Publish failure diagnostics with build and device context for native crash symbolication.
0994. [ ] Add clean-build and repeat-build validation for native crash symbolication.
0995. [ ] Require evidence and explicit pass status before marking native crash symbolication complete.
0996. [ ] Add reproducible unit or integration tests for APK and dependency verification.
0997. [ ] Add malformed-input and boundary-value coverage for APK and dependency verification.
0998. [ ] Publish failure diagnostics with build and device context for APK and dependency verification.
0999. [ ] Add clean-build and repeat-build validation for APK and dependency verification.
1000. [ ] Require evidence and explicit pass status before marking APK and dependency verification complete.
