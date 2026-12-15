import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MastersDocumentComponent } from './masters-document.component';

describe('MastersDocumentComponent', () => {
  let component: MastersDocumentComponent;
  let fixture: ComponentFixture<MastersDocumentComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MastersDocumentComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MastersDocumentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
