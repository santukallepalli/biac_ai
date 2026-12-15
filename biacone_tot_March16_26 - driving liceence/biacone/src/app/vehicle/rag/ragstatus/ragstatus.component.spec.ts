import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { RagstatusComponent } from './ragstatus.component';

describe('RagstatusComponent', () => {
  let component: RagstatusComponent;
  let fixture: ComponentFixture<RagstatusComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ RagstatusComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RagstatusComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
