/*
 * This file is part of adventurex, licensed under the MIT License.
 *
 * Copyright (c) 2017-2026 PaperMC
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package io.papermc.adventurex.nbt.dfu;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.RecordBuilder;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;

final class CompoundBinaryTagRecordBuilder extends RecordBuilder.AbstractStringBuilder<BinaryTag, CompoundBinaryTag.Builder> {
  CompoundBinaryTagRecordBuilder(final BinaryTagOps ops) {
    super(ops);
  }

  @Override
  protected CompoundBinaryTag.Builder initBuilder() {
    return CompoundBinaryTag.builder();
  }

  @Override
  protected CompoundBinaryTag.Builder append(final String key, final BinaryTag value, final CompoundBinaryTag.Builder builder) {
    return builder.put(key, value);
  }

  @Override
  protected DataResult<BinaryTag> build(final CompoundBinaryTag.Builder builder, final BinaryTag prefix) {
    if (prefix.equals(this.ops().empty())) {
      return DataResult.success(builder.build());
    } else if (prefix instanceof final CompoundBinaryTag compoundBinaryTag) {
      return DataResult.success(CompoundBinaryTag.builder().put(compoundBinaryTag).put(builder.build()).build());
    } else {
      return DataResult.error(() -> "Expected a compound, got " + prefix.type(), prefix);
    }
  }
}
