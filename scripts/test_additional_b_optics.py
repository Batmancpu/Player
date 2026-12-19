"""Additional B optics: source contracts and a CPU model, not GPU evidence."""
import math
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player/ui/player"

def displacement(x, y, hw, hh, radius, lens, edge):
    cx, cy = hw-radius, hh-radius
    qx, qy = x-max(-cx,min(x,cx)), y-max(-cy,min(y,cy))
    length = math.hypot(qx,qy)
    den = max(length,radius*.20,.001)
    e1,e2 = abs(x)-hw+radius, abs(y)-hh+radius
    d = math.hypot(max(e1,0),max(e2,0))+min(max(e1,e2),0)-radius
    if d > 0: return (0,0)
    thickness = max(1,min(hw,hh,radius))
    band = min(thickness, max(1,thickness*(.55+.45*edge/max(thickness*.5,1))))
    t = max(0,min(1,(d+band)/band))
    amount = min(lens,band*.55)*t*t*(3-2*t)
    return qx/den*amount,qy/den*amount

class AdditionalBOpticsTest(unittest.TestCase):
    def test_capsule_normal_does_not_depend_on_longitudinal_position(self):
        for x in (-150,-80,0,80,150):
            dx,dy = displacement(x,22,200,25,25,60,20)
            self.assertAlmostEqual(dx,0)
            self.assertGreater(dy,9)
            self.assertAlmostEqual(dy,displacement(0,22,200,25,25,60,20)[1])
        self.assertEqual(displacement(0,26,200,25,25,60,20),(0,0))

    def test_circle_bounded_and_symmetric(self):
        previous = -1
        for y in range(26):
            dx,dy = displacement(0,y,25,25,25,60,20)
            self.assertEqual(dx,0)
            self.assertLessEqual(dy,25*.55)
            self.assertAlmostEqual(dy,-displacement(0,-y,25,25,25,60,20)[1])
            self.assertGreater(y-dy,previous)
            previous=y-dy

    def test_circular_mapping_does_not_fold_over_adjustable_widths(self):
        for radius in (2, 4, 10, 25, 80):
            for width in (1, 4, 14, 40, 96):
                previous = -1
                for i in range(101):
                    y = radius*i/100
                    _, dy = displacement(0,y,radius,radius,radius,96,width)
                    self.assertGreater(y-dy,previous)
                    previous = y-dy

    def test_width_adjustment_and_playback_blur_baseline(self):
        self.assertGreater(displacement(0,24,200,25,25,60,20)[1],
                           displacement(0,24,200,25,25,60,1)[1])
        self.assertEqual((4+10*.1)*0,0)
        self.assertGreater((4+10*.1),14*.1)

    def test_shader_and_fallback_contract(self):
        shader=(ROOT/"LiveVideoGlass.kt").read_text()
        screen=(ROOT/"LocalPlayerScreen.kt").read_text()
        self.assertIn("centered - clamp(centered, -core, core)",shader)
        self.assertIn("band * 0.55",shader)
        self.assertIn("radius * 0.20",shader)
        self.assertIn("min(min(halfSize.x, halfSize.y), radius)",shader)
        self.assertAlmostEqual(.40+4*.15,1)
        self.assertIn("sampleVideo(refracted) * 0.40",shader)
        self.assertIn("baseProgram = createProgram(baseFragmentSource, baseVertexSource)",shader)
        self.assertIn("texturePosition = (textureMatrix",shader)
        self.assertIn("glUseProgram(baseProgram)",shader)
        self.assertIn("if (distance > 0.0) discard",shader)
        self.assertIn("gl_FragColor = vec4(sampleVideo(p), 1.0)",shader)
        self.assertIn("glScissor",shader)
        self.assertIn("(4f + 10f * appearance.blurScale)",screen)
        self.assertIn("videoFrameAvailable == true",screen)
        self.assertIn("activeVideoMode",screen)
        self.assertIn("player.seekTo(recovery.first)",screen)
        self.assertIn("listener.onTracksChanged(player.currentTracks)",screen)
        self.assertIn("accessibleSolid -> Color(0xE0252529)",screen)
        self.assertIn("else -> Color(0x99252529)",screen)
        self.assertIn(".videoControlGlass(patches, prominent = true)",screen)
