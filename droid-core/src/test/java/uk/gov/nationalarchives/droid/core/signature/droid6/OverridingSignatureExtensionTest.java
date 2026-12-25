/*
 * Copyright (c) 2016, The National Archives <pronom@nationalarchives.gov.uk>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following
 * conditions are met:
 *
 *  * Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 *
 *  * Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 *
 *  * Neither the name of the The National Archives nor the
 *    names of its contributors may be used to endorse or promote products
 *    derived from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR
 * PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
 * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package uk.gov.nationalarchives.droid.core.signature.droid6;

import java.util.List;

import org.junit.Test;
import uk.gov.nationalarchives.droid.core.signature.FileFormat;
import uk.gov.nationalarchives.droid.core.signature.FileFormatCollection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class OverridingSignatureExtensionTest {

    @Test
    public void excludesOnlyOverriddenFormatsFromTentativeExtensionMatches() {
        FileFormat mapped = new FileFormat();
        mapped.setAttributeValue("PUID", "test/1");
        mapped.setExtension("mix");
        mapped.setExtension("Solo");
        FileFormat extensionOnly = new FileFormat();
        extensionOnly.setAttributeValue("PUID", "test/2");
        extensionOnly.setExtension("MiX");

        FileFormatCollection formats = new FileFormatCollection();
        formats.addFileFormat(mapped);
        formats.addFileFormat(extensionOnly);
        FFSignatureFile file = new FFSignatureFile();
        file.setFileFormatCollection(formats);
        file.setInternalSignatureCollection(new InternalSignatureCollection());
        file.prepareForUse();
        assertEquals(List.of(mapped, extensionOnly), file.getTentativeFormatsForExtension("mIx"));

        // A container file can refer to a format absent from the binary definitions.
        file.puidHasOverridingSignatures("test/missing");
        file.puidHasOverridingSignatures("test/1");
        file.puidHasOverridingSignatures("test/1");

        assertEquals(List.of(extensionOnly), file.getTentativeFormatsForExtension("mIx"));
        assertNull(file.getTentativeFormatsForExtension("solo"));
        assertEquals(List.of(mapped, extensionOnly), file.getFileFormatsForExtension("mix"));
        assertEquals(List.of(mapped), file.getFileFormatsForExtension("SOLO"));
    }
}
